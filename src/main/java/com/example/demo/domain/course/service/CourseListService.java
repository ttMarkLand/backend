package com.example.demo.domain.course.service;

import com.example.demo.base.attachment.service.AttachmentDownloadService;
import com.example.demo.base.enums.AttPurpose;
import com.example.demo.domain.course.dto.*;
import com.example.demo.domain.course.entity.*;
import com.example.demo.domain.course.repository.*;
import com.example.demo.domain.course.spec.CourseListSpecification;
import com.example.demo.domain.entitlement.repository.UserEntitlementAccessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseListService {

    private final CourseRepository courseRepository;
    private final CourseAttRepository courseAttRepository;
    private final CourseSectionRepository courseSectionRepository;
    private final CoursesCurriculumRepository coursesCurriculumRepository;
    private final LearningSkillRepository learningSkillRepository;

    private final CourseWishlistRepository courseWishlistRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final UserEntitlementAccessRepository userEntitlementAccessRepository;

    private final AttachmentDownloadService attachmentDownloadService;

    public CourseListRes list() {
        return list(null);
    }

    // (선택) 로그인 사용자 기준 찜 상태까지 포함해서 list 하고 싶을 때 사용
    public CourseListRes list(Long viewerUserId) {
        List<Course> courses = courseRepository.findAllWithUserOrderByCreatedAtDesc();
        if (courses.isEmpty()) {
            return new CourseListRes(List.of());
        }
        List<CourseListDto> items = assembleDtos(courses, viewerUserId);
        return new CourseListRes(items);
    }

    /* 서버 페이징 */
    public CourseListPageRes pageList(CourseListPageReq req) {
        return pageList(req, null);
    }

    /* 서버 페이징 (로그인 사용자 찜 상태 포함 버전) */
    public CourseListPageRes pageList(CourseListPageReq req, Long viewerUserId) {
        Sort sort = Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id")
        );
        Pageable pageable = PageRequest.of(req.pageNumber(), req.pageSize(), sort);

        Specification<Course> spec = CourseListSpecification.build(req);

        Page<Course> coursePage = courseRepository.findAll(spec, pageable);
        List<Course> courses = coursePage.getContent();

        if (courses.isEmpty()) {
            return new CourseListPageRes(List.of(), PageMeta.from(coursePage));
        }

        List<CourseListDto> items = assembleDtos(courses, viewerUserId);

        return new CourseListPageRes(items, PageMeta.from(coursePage));
    }

    /** =========================
     *  DTO 조립(공통)
     *  ========================= */
    private List<CourseListDto> assembleDtos(List<Course> courses, Long viewerUserId) {

        List<Long> courseIds = courses.stream().map(Course::getId).toList();

        // ✅ (추가) 찜 상태: 로그인 사용자일 때만 courseIds 기준 배치 조회
        // viewerUserId == null 이면 빈 Set -> contains는 전부 false
        Set<Long> wishedCourseIds = (viewerUserId == null)
                ? Set.of()
                : new HashSet<>(courseWishlistRepository.findCourseIdsByUserIdAndCourseIdIn(viewerUserId, courseIds));

        // ✅ (추가) 별점/리뷰수 집계 (courseIds 기준 1쿼리)
        Map<Long, CourseRatingAgg> ratingAggByCourseId =
                courseReviewRepository.aggregateByCourseIds(courseIds).stream()
                        .collect(Collectors.toMap(CourseRatingAgg::courseId, it -> it));

        // ✅ (추가) 수강권한 보유자 수 집계 (courseIds 기준 1쿼리)
        Map<Long, Long> entitledCountByCourseId =
                userEntitlementAccessRepository.countByCourseIds(courseIds).stream()
                        .collect(Collectors.toMap(CourseEntitledAgg::courseId, CourseEntitledAgg::entitledUserCount));

        // 2) 섹션
        List<CourseSections> sections = courseSectionRepository.findByCourseIdInOrderBySortOrderAsc(courseIds);
        Map<Long, List<CourseSections>> sectionsByCourseId = sections.stream()
                .collect(Collectors.groupingBy(
                        CourseSections::getCourseId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<Long> sectionIds = sections.stream().map(CourseSections::getId).toList();

        // 3) 회차
        List<CoursesCurriculum> curriculums = sectionIds.isEmpty()
                ? List.of()
                : coursesCurriculumRepository.findByCourseSectionIdInOrderBySortOrderAsc(sectionIds);

        Map<Long, List<CoursesCurriculum>> currBySectionId = curriculums.stream()
                .collect(Collectors.groupingBy(
                        CoursesCurriculum::getCourseSectionId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // 4) 첨부
        List<CourseAtt> atts = courseAttRepository.findByCourseIdIn(courseIds);

        Map<Long, List<CourseAtt>> attsByCourseId = atts.stream()
                .collect(Collectors.groupingBy(CourseAtt::getCourseId));

        Map<Long, List<CourseAtt>> attsByCurriculumId = atts.stream()
                .filter(a -> a.getCoursesCurriculumId() != null)
                .collect(Collectors.groupingBy(CourseAtt::getCoursesCurriculumId));

        // 5) 스킬
        List<LearningSkill> skills = learningSkillRepository.findByCourseIdIn(courseIds);
        Map<Long, List<String>> skillsByCourseId = skills.stream()
                .collect(Collectors.groupingBy(
                        LearningSkill::getCourseId,
                        Collectors.mapping(LearningSkill::getSkill, Collectors.toList())
                ));

        // 6) 썸네일 presign 배치
        List<Long> thumbnailAttIds = atts.stream()
                .filter(a -> a.getCoursesCurriculumId() == null)
                .filter(a -> a.getAttPurpose() == AttPurpose.COURSE_THUMBNAIL)
                .map(CourseAtt::getId)
                .distinct()
                .toList();

        Map<Long, PresignDownloadRes.Item> presignedThumbByAttId = new HashMap<>();
        if (!thumbnailAttIds.isEmpty()) {
            PresignDownloadRes presignRes =
                    attachmentDownloadService.presignDownload(new PresignDownloadReq(thumbnailAttIds));

            for (PresignDownloadRes.Item item : presignRes.items()) {
                presignedThumbByAttId.put(item.attId(), item);
            }
        }

        // 7) 최종 DTO
        List<CourseListDto> items = new ArrayList<>(courses.size());

        for (Course c : courses) {
            Long courseId = c.getId();
            List<CourseAtt> courseAtts = attsByCourseId.getOrDefault(courseId, List.of());

            // ✅ (추가) 평점/리뷰수/권한보유자수
            CourseRatingAgg r = ratingAggByCourseId.get(courseId);
            Double avgStar = (r == null) ? null : r.avgStar();
            Long reviewCount = (r == null) ? 0L : r.reviewCount();
            Long entitledUserCount = entitledCountByCourseId.getOrDefault(courseId, 0L);

            // ✅ (추가) 찜 여부
            Boolean isWished = wishedCourseIds.contains(courseId);

            // 7-1) 썸네일(코스 레벨) presign URL 포함
            CourseAtt thumbAtt = firstCourseLevelByPurpose(courseAtts, AttPurpose.COURSE_THUMBNAIL);
            PresignedAttachmentDto thumbnail = null;
            if (thumbAtt != null) {
                PresignDownloadRes.Item p = presignedThumbByAttId.get(thumbAtt.getId());
                if (p != null) {
                    thumbnail = new PresignedAttachmentDto(
                            thumbAtt.getId(),
                            p.url(),
                            p.expiresAt(),
                            thumbAtt.getContentType()
                    );
                }
            }

            // 7-2) 대표영상(코스 레벨) 메타만
            CourseAtt introAtt = firstCourseLevelByPurpose(courseAtts, AttPurpose.COURSE_INTRO_VIDEO);
            AttachmentMetaDto introVideo = (introAtt == null) ? null : toMeta(introAtt);

            // 7-3) 섹션/회차/자료
            List<SectionDto> sectionDtos = new ArrayList<>();
            for (CourseSections s : sectionsByCourseId.getOrDefault(courseId, List.of())) {

                List<CurriculumDto> curriculumDtos = new ArrayList<>();

                for (CoursesCurriculum cur : currBySectionId.getOrDefault(s.getId(), List.of())) {
                    List<AttachmentMetaDto> materials = attsByCurriculumId
                            .getOrDefault(cur.getId(), List.of())
                            .stream()
                            .map(this::toMeta)
                            .toList();

                    curriculumDtos.add(new CurriculumDto(
                            cur.getId(),
                            cur.getTitle(),
                            cur.getSortOrder(),
                            materials
                    ));
                }

                sectionDtos.add(new SectionDto(
                        s.getId(),
                        s.getTitle(),
                        s.getSortOrder(),
                        curriculumDtos
                ));
            }

            String creatorName = (c.getUser() != null)
                    ? String.valueOf(c.getUser().getNickname())
                    : String.valueOf(c.getUserId());

            List<String> learningSkills = skillsByCourseId.getOrDefault(courseId, List.of());

            items.add(new CourseListDto(
                    courseId,
                    c.getCourseName(),
                    c.getStatus(),
                    c.getPrice(),
                    c.getLanguageCode(),
                    c.getDescription(),
                    c.getCreatedAt(),

                    c.getUserId(),
                    creatorName,

                    avgStar,
                    reviewCount,
                    entitledUserCount,

                    // ✅ 여기 추가
                    isWished,

                    thumbnail,
                    introVideo,
                    sectionDtos,
                    learningSkills
            ));
        }

        return items;
    }

    public CourseListRes wishlistList(Long viewerUserId) {
        if (viewerUserId == null) {
            // 네 프로젝트 ErrorCode에 맞춰 바꿔
            throw new com.example.demo.base.exception.BusinessException(
                    com.example.demo.base.exception.ErrorCode.UNAUTHORIZED
            );
        }

        List<Long> courseIds = courseWishlistRepository.findCourseIdsByUserIdOrderByCreatedAtDesc(viewerUserId);
        if (courseIds.isEmpty()) {
            return new CourseListRes(List.of());
        }

        List<Course> unordered = courseRepository.findAllById(courseIds);

        Map<Long, Course> byId = unordered.stream()
                .collect(Collectors.toMap(Course::getId, c -> c));

        List<Course> ordered = courseIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();

        // ✅ viewerUserId 넘겨야 isWished가 true로 내려감
        List<CourseListDto> items = assembleDtos(ordered, viewerUserId);

        return new CourseListRes(items);
    }

    /* 코스 레벨 첨부만 대상으로 목적별 첫 번째 */
    private CourseAtt firstCourseLevelByPurpose(List<CourseAtt> atts, AttPurpose purpose) {
        for (CourseAtt a : atts) {
            if (a.getCoursesCurriculumId() != null) continue;
            if (a.getAttPurpose() == purpose) return a;
        }
        return null;
    }

    private AttachmentMetaDto toMeta(CourseAtt a) {
        return new AttachmentMetaDto(
                a.getId(),
                a.getAttPurpose(),
                a.getOriginalFileName(),
                a.getContentType(),
                a.getFileSizeBytes(),
                a.getChecksum()
        );
    }
}
