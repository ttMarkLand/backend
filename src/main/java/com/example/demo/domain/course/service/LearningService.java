package com.example.demo.domain.course.service;

import com.example.demo.base.attachment.service.AttachmentDownloadService;
import com.example.demo.base.enums.AttPurpose;
import com.example.demo.base.enums.LearningProgressEventType;
import com.example.demo.base.enums.LearningUnitStatus;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.course.dto.PresignDownloadReq;
import com.example.demo.domain.course.dto.PresignDownloadRes;
import com.example.demo.domain.course.dto.learning.*;
import com.example.demo.domain.course.entity.*;
import com.example.demo.domain.course.repository.*;
import com.example.demo.domain.entitlement.entity.UserEntitlementAccess;
import com.example.demo.domain.entitlement.repository.UserEntitlementAccessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LearningService {

    private static final int DEFAULT_CHUNK_SIZE_SEC = 10;
    private static final double COMPLETE_THRESHOLD = 0.90; // 90%

    private final CourseRepository courseRepo;
    private final CourseSectionRepository courseSectionRepo;
    private final CoursesCurriculumRepository courseCurriculumRepo;
    private final CourseAttRepository courseAttRepo;

    private final UserEntitlementAccessRepository userEntitlementAccessRepo;

    private final UserCourseUnitProgressRepository progressRepo;

    private final AttachmentDownloadService attachmentDownloadService;

    @Transactional(readOnly = true)
    public LearningCoursePageRes getCoursePage(Long courseId, Long userId) {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND));

        validateCourseAccess(courseId, userId);

        // 챕터
        List<CourseSections> sections = courseSectionRepo.findByCourseIdInOrderBySortOrderAsc(List.of(courseId));
        List<Long> sectionIds = sections.stream().map(CourseSections::getId).toList();

        // 회차
        List<CoursesCurriculum> curriculums = sectionIds.isEmpty()
                ? List.of()
                : courseCurriculumRepo.findByCourseSectionIdInOrderBySortOrderAsc(sectionIds);

        Map<Long, List<CoursesCurriculum>> unitsBySectionId = curriculums.stream()
                .collect(Collectors.groupingBy(
                        CoursesCurriculum::getCourseSectionId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // 유저 진도(한 번에)
        List<UserCourseUnitProgress> progresses = progressRepo.findByUserIdAndCourseId(userId, courseId);
        Map<Long, UserCourseUnitProgress> progressByUnitId = progresses.stream()
                .collect(Collectors.toMap(
                        UserCourseUnitProgress::getCourseUnitId,
                        p -> p,
                        (a, b) -> a
                ));

        // durationSec 매핑 (영상만 업로드 정책이니까 COURSE_VIDEO만)
        Map<Long, Integer> durationByUnitId = new HashMap<>();
        List<CourseAtt> videoAtts = courseAttRepo.findByCourseIdAndAttPurpose(courseId, AttPurpose.COURSE_VIDEO);
        for (CourseAtt att : videoAtts) {
            Long unitId = att.getCoursesCurriculumId();
            Integer d = att.getDurationSec();
            if (unitId != null && d != null && d > 0) {
                durationByUnitId.put(unitId, d);
            }
        }

        List<LearningChapterRes> chapterResList = new ArrayList<>(sections.size());
        for (CourseSections section : sections) {
            List<CoursesCurriculum> units = unitsBySectionId.getOrDefault(section.getId(), List.of());

            List<LearningUnitRes> unitResList = new ArrayList<>(units.size());
            for (CoursesCurriculum unit : units) {
                UserCourseUnitProgress p = progressByUnitId.get(unit.getId());

                LearningUnitStatus status;
                Integer lastPos = null;
                Boolean isCompleted = false;

                if (p == null) {
                    status = LearningUnitStatus.NOT_STARTED;
                } else {
                    lastPos = p.getLastPositionSec();
                    isCompleted = p.isCompleted();

                    if (p.isCompleted()) status = LearningUnitStatus.COMPLETED;
                    else if (p.getWatchedChunkCount() > 0 || (lastPos != null && lastPos > 0)) status = LearningUnitStatus.IN_PROGRESS;
                    else status = LearningUnitStatus.NOT_STARTED;
                }

                unitResList.add(
                        LearningUnitRes.builder()
                                .coursesCurriculumId(unit.getId())
                                .title(unit.getTitle())
                                .sortOrder(unit.getSortOrder())
                                .durationSec(durationByUnitId.get(unit.getId()))
                                .status(status)
                                .lastPositionSec(lastPos)
                                .isCompleted(isCompleted)
                                .build()
                );
            }

            chapterResList.add(
                    LearningChapterRes.builder()
                            .courseSectionId(section.getId())
                            .title(section.getTitle())
                            .sortOrder(section.getSortOrder())
                            .units(unitResList)
                            .build()
            );
        }

        Integer totalUnitsCount = course.getTotalUnitsCount();

        return LearningCoursePageRes.builder()
                .courseId(course.getId())
                .courseTitle(course.getCourseName())
                .totalUnitsCount(totalUnitsCount)
                .chapters(chapterResList)
                .build();
    }

    @Transactional
    public LearningPlaybackRes playback(Long coursesCurriculumId, Long userId) {
        UnitContext ctx = loadUnitContext(coursesCurriculumId);

        validateCourseAccess(ctx.courseId(), userId);

        CourseAtt videoAtt = findVideoAtt(coursesCurriculumId);

        if (!Objects.equals(videoAtt.getCourseId(), ctx.courseId())) {
            throw new BusinessException(ErrorCode.CONFLICT, "video course mismatch: curriculumId=" + coursesCurriculumId);
        }

        Integer durationSecObj = videoAtt.getDurationSec();
        if (durationSecObj == null || durationSecObj <= 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "durationSec missing: courseAttId=" + videoAtt.getId());
        }
        int durationSecFromAtt = durationSecObj;

        LocalDateTime now = LocalDateTime.now();

        UserCourseUnitProgress progress = progressRepo.findByUserIdAndCourseUnitId(userId, coursesCurriculumId)
                .orElseGet(() -> UserCourseUnitProgress.builder()
                        .userId(userId)
                        .courseId(ctx.courseId())
                        .courseUnitId(coursesCurriculumId)
                        .durationSec(durationSecFromAtt)
                        .chunkSizeSec(DEFAULT_CHUNK_SIZE_SEC)
                        .watchedChunkCount(0)
                        .lastPositionSec(0)
                        .lastAccessedAt(now)
                        .completed(false)
                        .build());

        // ✅ durationSec가 8 같은 값으로 잘못 저장돼도 무조건 att 기준으로 동기화 (0:08 문제 제거)
        if (progress.getDurationSec() <= 0 || progress.getDurationSec() != durationSecFromAtt) {
            progress.setDurationSec(durationSecFromAtt);
        }
        if (progress.getChunkSizeSec() <= 0) {
            progress.setChunkSizeSec(DEFAULT_CHUNK_SIZE_SEC);
        }

        int durationSec = progress.getDurationSec();
        int chunkSize = progress.getChunkSizeSec();
        int totalChunks = calcTotalChunks(durationSec, chunkSize);

        // ✅ bitmap 길이 보정
        byte[] bitmap = ensureBitmap(progress.getWatchedChunks(), totalChunks);
        progress.setWatchedChunks(bitmap);

        // ✅ watchedChunkCount 정합성 복구(비트맵 기준)
        int recount = countWatchedChunks(bitmap, totalChunks);
        if (progress.getWatchedChunkCount() != recount) {
            progress.setWatchedChunkCount(recount);
        }

        // ✅ lastPositionSec clamp
        int lastPos = clamp(progress.getLastPositionSec(), 0, durationSec);
        if (progress.getLastPositionSec() != lastPos) {
            progress.setLastPositionSec(lastPos);
        }

        progress.setLastAccessedAt(now);
        progressRepo.save(progress);

        PresignDownloadRes presigned = attachmentDownloadService.presignDownload(new PresignDownloadReq(List.of(videoAtt.getId())));
        if (presigned == null || presigned.items() == null || presigned.items().isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "presign result empty: attId=" + videoAtt.getId());
        }
        PresignDownloadRes.Item item = presigned.items().get(0);

        double progressPercent = calcProgressPercent(progress.getWatchedChunkCount(), totalChunks);

        List<WatchedRangeRes> ranges = bitmapToRanges(
                bitmap,
                totalChunks,
                chunkSize,
                durationSec
        );

        return LearningPlaybackRes.builder()
                .coursesCurriculumId(coursesCurriculumId)
                .presignedUrl(item.url())
                .expiresAt(item.expiresAt())
                .durationSec(durationSec)
                .chunkSizeSec(chunkSize)
                .resumeLastSec(progress.getLastPositionSec())
                .progressPercent(progressPercent)
                .isCompleted(progress.isCompleted())
                .watchedRanges(ranges)
                .build();
    }

    @Transactional
    public LearningProgressUpdateRes updateProgress(Long coursesCurriculumId, LearningProgressUpdateReq req, Long userId) {
        UnitContext ctx = loadUnitContext(coursesCurriculumId);
        validateCourseAccess(ctx.courseId(), userId);

        LearningProgressEventType eventType = req.eventType();
        if (eventType == null) {
            throw new BusinessException(ErrorCode.CONFLICT, "eventType missing");
        }

        CourseAtt videoAtt = findVideoAtt(coursesCurriculumId);

        if (!Objects.equals(videoAtt.getCourseId(), ctx.courseId())) {
            throw new BusinessException(ErrorCode.CONFLICT, "video course mismatch: curriculumId=" + coursesCurriculumId);
        }

        Integer durationSecObj = videoAtt.getDurationSec();
        if (durationSecObj == null || durationSecObj <= 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "durationSec missing: courseAttId=" + videoAtt.getId());
        }
        int durationSecFromAtt = durationSecObj;

        LocalDateTime now = LocalDateTime.now();

        // progress upsert
        UserCourseUnitProgress progress = progressRepo.findByUserIdAndCourseUnitId(userId, coursesCurriculumId)
                .orElseGet(() -> UserCourseUnitProgress.builder()
                        .userId(userId)
                        .courseId(ctx.courseId())
                        .courseUnitId(coursesCurriculumId)
                        .durationSec(durationSecFromAtt)
                        .chunkSizeSec(DEFAULT_CHUNK_SIZE_SEC)
                        .watchedChunkCount(0)
                        .lastPositionSec(0)
                        // ✅ 추가 필드(엔티티에 있어야 함)
                        .lastSeenSec(0)
                        .lastClientEpochMs(null)
                        .lastAccessedAt(now)
                        .completed(false)
                        .build());

        // ✅ durationSec 동기화(attachment 기준)
        if (progress.getDurationSec() <= 0 || progress.getDurationSec() != durationSecFromAtt) {
            progress.setDurationSec(durationSecFromAtt);
        }
        if (progress.getChunkSizeSec() <= 0) {
            progress.setChunkSizeSec(DEFAULT_CHUNK_SIZE_SEC);
        }

        int durationSec = progress.getDurationSec();
        int chunkSize = progress.getChunkSizeSec();
        int totalChunks = calcTotalChunks(durationSec, chunkSize);

        // ✅ bitmap/카운트 정합성 복구
        byte[] bitmap = ensureBitmap(progress.getWatchedChunks(), totalChunks);
        progress.setWatchedChunks(bitmap);

        int recount = countWatchedChunks(bitmap, totalChunks);
        if (progress.getWatchedChunkCount() != recount) {
            progress.setWatchedChunkCount(recount);
        }

        // ✅ clamp (resume/seen)
        int oldResume = clamp(progress.getLastPositionSec(), 0, durationSec);
        if (progress.getLastPositionSec() != oldResume) {
            progress.setLastPositionSec(oldResume);
        }

        int oldSeen = clamp(progress.getLastSeenSec(), 0, durationSec);
        if (progress.getLastSeenSec() != oldSeen) {
            progress.setLastSeenSec(oldSeen);
        }

        // client time (out-of-order 방지)
        Long clientMs = req.clientEpochMs();
        if (clientMs == null) {
            // best-effort (프론트가 항상 보내는 게 정석)
            clientMs = System.currentTimeMillis();
        }

        Long lastMs = progress.getLastClientEpochMs();
        if (lastMs != null && clientMs <= lastMs) {
            // ✅ 더 과거 요청이면 무시(역행 방지). 현재 상태 그대로 반환
            return buildProgressUpdateRes(progress, bitmap, totalChunks, chunkSize, durationSec);
        }

        // new position
        int newPos;
        if (eventType == LearningProgressEventType.ENDED) {
            newPos = durationSec;
        } else {
            newPos = clamp(req.positionSec(), 0, durationSec);
        }

        // ---------------------------------------
        // ✅ 1) SEEK는 coverage(청크) 증가 금지
        // ---------------------------------------
        if (eventType == LearningProgressEventType.SEEK) {
            progress.setLastSeenSec(newPos);          // coverage 기준 위치만 이동
            progress.setLastClientEpochMs(clientMs);
            progress.setLastAccessedAt(now);

            // resume(lastPositionSec)는 여기서 건드리지 않음 (이어보기 리셋 방지)
            progressRepo.save(progress);

            return buildProgressUpdateRes(progress, bitmap, totalChunks, chunkSize, durationSec);
        }

        // ---------------------------------------
        // ✅ 2) 자연 증가 검증 (Δpos <= Δt*rate + epsilon)
        // ---------------------------------------
        boolean canMark = false;

        if (newPos > oldSeen) {
            int deltaPos = newPos - oldSeen;

            int allowedForwardSec = chunkSize * 3; // fallback(첫 요청/타임스탬프 없을 때)
            if (lastMs != null) {
                double dtSec = Math.max(0.0, (clientMs - lastMs) / 1000.0);

                double rate = (req.playbackRate() == null) ? 1.0 : req.playbackRate();
                // 안전 클램프(정책)
                if (rate < 0.5) rate = 0.5;
                if (rate > 4.0) rate = 4.0;

                int epsilon = 2; // floor/이벤트지연 오차(초)
                allowedForwardSec = (int) Math.ceil(dtSec * rate) + epsilon;

                // 너무 커지지 않게 상한(정책). 예: 6청크(60초)
                int hardCap = chunkSize * 6;
                if (allowedForwardSec > hardCap) allowedForwardSec = hardCap;

                // 최소 1초는 허용
                if (allowedForwardSec < 1) allowedForwardSec = 1;
            }

            if (deltaPos <= allowedForwardSec) {
                canMark = true;
            }
        }

        // ---------------------------------------
        // ✅ 3) coverage 마킹
        // - HEARTBEAT/PAUSE/ENDED에서만
        // - 자연 증가일 때만
        // ---------------------------------------
        if (newPos > oldSeen && canMark) {
            int newlySet = markWatchedRange(bitmap, oldSeen, newPos, chunkSize, totalChunks);
            if (newlySet > 0) {
                progress.setWatchedChunkCount(progress.getWatchedChunkCount() + newlySet);
            }
        }

        // ---------------------------------------
        // ✅ 4) lastSeenSec는 항상 최신으로 (단, 역행 방지)
        // ---------------------------------------
        int nextSeen = Math.max(oldSeen, newPos);
        progress.setLastSeenSec(nextSeen);

        // ---------------------------------------
        // ✅ 5) resume(lastPositionSec)는 PAUSE/ENDED에서만 갱신
        // ---------------------------------------
        if (eventType == LearningProgressEventType.PAUSE || eventType == LearningProgressEventType.ENDED) {
            progress.setLastPositionSec(newPos);
        }

        progress.setWatchedChunks(bitmap);
        progress.setLastClientEpochMs(clientMs);
        progress.setLastAccessedAt(now);

        // ✅ 완료 판정(90% 이상)
        if (!progress.isCompleted()) {
            int threshold = (int) Math.ceil(totalChunks * COMPLETE_THRESHOLD);
            if (progress.getWatchedChunkCount() >= threshold) {
                progress.setCompleted(true);
                progress.setCompletedAt(now);
            }
        }

        progressRepo.save(progress);

        return buildProgressUpdateRes(progress, bitmap, totalChunks, chunkSize, durationSec);
    }

    /**
     * ✅ updateProgress 응답 생성(공통)
     */
    private LearningProgressUpdateRes buildProgressUpdateRes(
            UserCourseUnitProgress progress,
            byte[] bitmap,
            int totalChunks,
            int chunkSize,
            int durationSec
    ) {
        double progressPercent = calcProgressPercent(progress.getWatchedChunkCount(), totalChunks);
        List<WatchedRangeRes> ranges = bitmapToRanges(bitmap, totalChunks, chunkSize, durationSec);

        return LearningProgressUpdateRes.builder()
                .resumeLastSec(progress.getLastPositionSec())
                .progressPercent(progressPercent)
                .isCompleted(progress.isCompleted())
                .watchedRanges(ranges)
                .build();
    }


    // ✅ 마이페이지(내 학습 목록)
    @Transactional(readOnly = true)
    public List<LearningMyCourseRes> getMyCourses(Long userId) {

        // 1) 내가 보유한 강의 목록
        List<UserEntitlementAccess> accesses = userEntitlementAccessRepo.findByUserId(userId);
        if (accesses.isEmpty()) return List.of();

        List<Long> courseIds = accesses.stream()
                .map(UserEntitlementAccess::getCourseId)
                .distinct()
                .toList();

        // 2) courses 조회
        List<Course> courses = courseRepo.findAllById(courseIds);
        Map<Long, Course> courseById = courses.stream()
                .collect(Collectors.toMap(Course::getId, c -> c, (a, b) -> a));

        // 3) progress 일괄 조회
        List<UserCourseUnitProgress> progresses = progressRepo.findByUserIdAndCourseIdIn(userId, courseIds);
        Map<Long, List<UserCourseUnitProgress>> progressByCourseId = progresses.stream()
                .collect(Collectors.groupingBy(UserCourseUnitProgress::getCourseId));

        // 4) 총 분량(초) 합산
        List<CourseAtt> videoAtts = courseAttRepo.findByCourseIdInAndAttPurpose(courseIds, AttPurpose.COURSE_VIDEO);
        Map<Long, Integer> durationSumByCourseId = new HashMap<>();
        for (CourseAtt att : videoAtts) {
            Integer d = att.getDurationSec();
            if (d == null || d <= 0) continue;
            durationSumByCourseId.merge(att.getCourseId(), d, Integer::sum);
        }

        // ✅ 5) 썸네일 attId 매핑(코스별 최신 1개)
        List<CourseAtt> thumbAtts = courseAttRepo.findByCourseIdInAndAttPurpose(courseIds, AttPurpose.COURSE_THUMBNAIL);
        Map<Long, Long> thumbAttIdByCourseId = new HashMap<>();
        for (CourseAtt att : thumbAtts) {
            if (att.getCourseId() == null) continue;
            Long prev = thumbAttIdByCourseId.get(att.getCourseId());
            if (prev == null || att.getId() > prev) {
                thumbAttIdByCourseId.put(att.getCourseId(), att.getId());
            }
        }

        List<LearningMyCourseRes> result = new ArrayList<>(courseIds.size());

        for (Long courseId : courseIds) {
            Course course = courseById.get(courseId);
            if (course == null) continue;

            List<UserCourseUnitProgress> ps = progressByCourseId.getOrDefault(courseId, List.of());

            int completedUnits = (int) ps.stream()
                    .filter(UserCourseUnitProgress::isCompleted)
                    .count();

            LocalDateTime lastStudiedAt = ps.stream()
                    .map(UserCourseUnitProgress::getLastAccessedAt)
                    .filter(Objects::nonNull)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);

            int totalUnits = (course.getTotalUnitsCount() == null) ? 0 : course.getTotalUnitsCount();
            int progressPct = (totalUnits <= 0) ? 0 : (int) Math.round(completedUnits * 100.0 / totalUnits);

            String teacherName = (course.getUser() != null) ? course.getUser().getNickname() : null;

            Integer totalDurationSec = durationSumByCourseId.get(courseId);

            // ✅ 썸네일 presign (단건)
            String thumbnailUrl = null;
            LocalDateTime thumbnailExpiresAt = null;

            Long thumbAttId = thumbAttIdByCourseId.get(courseId);
            if (thumbAttId != null) {
                PresignDownloadRes presignedThumb =
                        attachmentDownloadService.presignDownload(new PresignDownloadReq(List.of(thumbAttId)));

                if (presignedThumb != null && presignedThumb.items() != null && !presignedThumb.items().isEmpty()) {
                    PresignDownloadRes.Item item = presignedThumb.items().get(0);
                    thumbnailUrl = item.url();
                    thumbnailExpiresAt = item.expiresAt();
                }
            }

            result.add(
                    LearningMyCourseRes.builder()
                            .courseId(courseId)
                            .courseTitle(course.getCourseName())
                            .languageCode(course.getLanguageCode())
                            .teacherName(teacherName)
                            .price(course.getPrice())
                            .totalUnitsCount(totalUnits)
                            .completedUnitsCount(completedUnits)
                            .progressPct(progressPct)
                            .lastStudiedAt(lastStudiedAt)
                            .totalDurationSec(totalDurationSec)
                            .thumbnailUrl(thumbnailUrl)
                            .thumbnailExpiresAt(thumbnailExpiresAt)
                            .build()
            );
        }

        // 최근 학습순 정렬
        result.sort((a, b) -> {
            LocalDateTime la = a.lastStudiedAt();
            LocalDateTime lb = b.lastStudiedAt();
            if (la == null && lb == null) return 0;
            if (la == null) return 1;
            if (lb == null) return -1;
            return lb.compareTo(la);
        });

        return result;
    }

    // -----------------------
    // 내부 헬퍼
    // -----------------------

    private void validateCourseAccess(Long courseId, Long userId) {
        userEntitlementAccessRepo.findByCourseIdAndUserId(courseId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.FORBIDDEN, "course access denied: courseId=" + courseId));
    }

    private UnitContext loadUnitContext(Long coursesCurriculumId) {
        CoursesCurriculum curriculum = courseCurriculumRepo.findById(coursesCurriculumId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "curriculum not found: " + coursesCurriculumId));

        CourseSections section = courseSectionRepo.findById(curriculum.getCourseSectionId())
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "course section not found: " + curriculum.getCourseSectionId()));

        return new UnitContext(section.getCourseId(), section, curriculum);
    }

    private CourseAtt findVideoAtt(Long coursesCurriculumId) {
        return courseAttRepo.findTop1ByCoursesCurriculumIdAndAttPurposeOrderByIdDesc(
                        coursesCurriculumId,
                        AttPurpose.COURSE_VIDEO
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.FILE_NOT_FOUND, "video attachment not found: curriculumId=" + coursesCurriculumId));
    }

    private record UnitContext(Long courseId, CourseSections section, CoursesCurriculum curriculum) {}

    private static int calcTotalChunks(int durationSec, int chunkSizeSec) {
        if (durationSec <= 0 || chunkSizeSec <= 0) return 0;
        return (durationSec + chunkSizeSec - 1) / chunkSizeSec;
    }

    private static double calcProgressPercent(int watchedChunkCount, int totalChunks) {
        if (totalChunks <= 0) return 0.0;
        double p = (watchedChunkCount * 100.0) / totalChunks;
        return Math.round(p * 10.0) / 10.0;
    }

    private static int clamp(int v, int min, int max) {
        if (v < min) return min;
        if (v > max) return max;
        return v;
    }

    private static byte[] ensureBitmap(byte[] existing, int totalChunks) {
        int needLen = (totalChunks + 7) / 8;
        if (needLen <= 0) return new byte[0];

        if (existing == null) return new byte[needLen];
        if (existing.length >= needLen) return existing;

        byte[] next = new byte[needLen];
        System.arraycopy(existing, 0, next, 0, existing.length);
        return next;
    }

    private static int countWatchedChunks(byte[] bitmap, int totalChunks) {
        if (bitmap == null || bitmap.length == 0 || totalChunks <= 0) return 0;
        int count = 0;
        for (int i = 0; i < totalChunks; i++) {
            if (getBit(bitmap, i)) count++;
        }
        return count;
    }

    private static boolean getBit(byte[] bitmap, int idx) {
        int byteIndex = idx / 8;
        int bitIndex = idx % 8;
        if (byteIndex < 0 || byteIndex >= bitmap.length) return false;
        return (bitmap[byteIndex] & (1 << bitIndex)) != 0;
    }

    private static boolean setBit(byte[] bitmap, int idx) {
        int byteIndex = idx / 8;
        int bitIndex = idx % 8;
        if (byteIndex < 0 || byteIndex >= bitmap.length) return false;
        int mask = 1 << bitIndex;
        boolean already = (bitmap[byteIndex] & mask) != 0;
        if (!already) {
            bitmap[byteIndex] = (byte) (bitmap[byteIndex] | mask);
            return true;
        }
        return false;
    }

    private static int markWatchedRange(byte[] bitmap, int startSec, int endSec, int chunkSizeSec, int totalChunks) {
        if (endSec <= startSec) return 0;
        if (chunkSizeSec <= 0 || totalChunks <= 0) return 0;

        int startChunk = startSec / chunkSizeSec;
        int endChunk = (Math.max(endSec - 1, 0)) / chunkSizeSec;

        if (startChunk < 0) startChunk = 0;
        if (endChunk > totalChunks - 1) endChunk = totalChunks - 1;

        int newly = 0;
        for (int i = startChunk; i <= endChunk; i++) {
            if (setBit(bitmap, i)) newly++;
        }
        return newly;
    }

    private static List<WatchedRangeRes> bitmapToRanges(byte[] bitmap, int totalChunks, int chunkSizeSec, int durationSec) {
        if (bitmap == null || bitmap.length == 0 || totalChunks <= 0) return List.of();

        List<WatchedRangeRes> ranges = new ArrayList<>();
        int i = 0;
        while (i < totalChunks) {
            while (i < totalChunks && !getBit(bitmap, i)) i++;
            if (i >= totalChunks) break;

            int start = i;
            while (i < totalChunks && getBit(bitmap, i)) i++;
            int endExclusiveChunk = i;

            int startSec = start * chunkSizeSec;
            int endSec = Math.min(endExclusiveChunk * chunkSizeSec, durationSec);

            ranges.add(WatchedRangeRes.builder()
                    .startSec(startSec)
                    .endSec(endSec)
                    .build());
        }
        return ranges;
    }
}
