package com.example.demo.domain.course.service;


import com.example.demo.base.attachment.service.AttachmentDownloadService;
import com.example.demo.base.enums.AttPurpose;
import com.example.demo.domain.course.dto.*;
import com.example.demo.domain.course.entity.*;
import com.example.demo.domain.course.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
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

    // 방금 만든 다운로드 presign 서비스
    private final AttachmentDownloadService attachmentDownloadService;

    public CourseApprovalListRes list() {

        // 1) 코스 + 작성자(가능하면 fetch join)
        List<Course> courses = courseRepository.findAllWithUserOrderByCreatedAtDesc();
        if (courses.isEmpty()) {
            return new CourseApprovalListRes(List.of());
        }

        List<Long> courseIds = courses.stream().map(Course::getId).toList();

        // 2) 섹션(챕터)
        List<CourseSections> sections = courseSectionRepository.findByCourseIdInOrderBySortOrderAsc(courseIds);
        Map<Long, List<CourseSections>> sectionsByCourseId = sections.stream()
                .collect(Collectors.groupingBy(
                        CourseSections::getCourseId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<Long> sectionIds = sections.stream().map(CourseSections::getId).toList();

        // 3) 회차(커리큘럼)
        List<CoursesCurriculum> curriculums = sectionIds.isEmpty()
                ? List.of()
                : coursesCurriculumRepository.findByCourseSectionIdInOrderBySortOrderAsc(sectionIds);

        Map<Long, List<CoursesCurriculum>> currBySectionId = curriculums.stream()
                .collect(Collectors.groupingBy(
                        CoursesCurriculum::getCourseSectionId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // 4) 첨부(코스 레벨 + 회차 레벨 전부)
        List<CourseAtt> atts = courseAttRepository.findByCourseIdIn(courseIds);

        Map<Long, List<CourseAtt>> attsByCourseId = atts.stream()
                .collect(Collectors.groupingBy(CourseAtt::getCourseId));

        Map<Long, List<CourseAtt>> attsByCurriculumId = atts.stream()
                .filter(a -> a.getCoursesCurriculumId() != null)
                .collect(Collectors.groupingBy(CourseAtt::getCoursesCurriculumId));

        // 5) 스킬 태그
        List<LearningSkill> skills = learningSkillRepository.findByCourseIdIn(courseIds);
        Map<Long, List<String>> skillsByCourseId = skills.stream()
                .collect(Collectors.groupingBy(
                        LearningSkill::getCourseId,
                        Collectors.mapping(LearningSkill::getSkill, Collectors.toList())
                ));

        // ✅ 6) 썸네일 presign을 "배치로 1번" 호출해서 attId -> presign 결과 Map 만들기
        // 코스 레벨 + 목적이 COURSE_THUMBNAIL 인 것만 뽑기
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

            // PresignDownloadRes / Item 이 record 라는 전제 (items(), attId())
            for (PresignDownloadRes.Item item : presignRes.items()) {
                presignedThumbByAttId.put(item.attId(), item);
            }
        }

        // 7) DTO 조립
        List<CourseApprovalItemDto> items = new ArrayList<>(courses.size());
        Duration ttl = Duration.ofMinutes(10); // 참고용 (실제 만료는 presignRes.expiresAt 사용)

        for (Course c : courses) {
            Long courseId = c.getId();
            List<CourseAtt> courseAtts = attsByCourseId.getOrDefault(courseId, List.of());

            // 7-1) 썸네일(코스 레벨, 즉시 표시) => presign URL 포함
            CourseAtt thumbAtt = firstCourseLevelByPurpose(courseAtts, AttPurpose.COURSE_THUMBNAIL);
            PresignedAttachmentDto thumbnail = null;
            if (thumbAtt != null) {
                PresignDownloadRes.Item p = presignedThumbByAttId.get(thumbAtt.getId());
                if (p != null) {
                    thumbnail = new PresignedAttachmentDto(
                            thumbAtt.getId(),
                            p.url(),
                            p.expiresAt(),      // ✅ LocalDateTime
                            thumbAtt.getContentType()
                    );
                }
            }

            // 7-2) 대표영상(코스 레벨, 클릭 시 presign) => 메타만
            // AttService 기준 목적명이 COURSE_INTRO_VIDEO 였으니 그걸로 맞춤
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

            // 7-4) creatorName (너 User 엔티티 필드에 맞춰 교체)
            String creatorName = (c.getUser() != null)
                    ? String.valueOf(c.getUser().getNickname()) //
                    : String.valueOf(c.getUserId());

            List<String> learningSkills = skillsByCourseId.getOrDefault(courseId, List.of());

            items.add(new CourseApprovalItemDto(
                    courseId,
                    c.getCourseName(),
                    c.getStatus(),
                    c.getPrice(),
                    c.getLanguageCode(),
                    c.getDescription(),
                    c.getCreatedAt(),   // LocalDateTime
                    c.getUserId(),
                    creatorName,
                    thumbnail,
                    introVideo,
                    sectionDtos,
                    learningSkills
            ));
        }

        return new CourseApprovalListRes(items);
    }

    /**
     * ✅ 코스 레벨 첨부만 대상으로 목적별 첫 번째 찾기
     * (coursesCurriculumId != null 인 "회차 자료"가 섞이는 걸 방지)
     */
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
                a.getAttPurpose(),     //
                a.getOriginalFileName(),
                a.getContentType(),
                a.getFileSizeBytes(),
                a.getChecksum()
        );
    }
}
