package com.example.demo.domain.course.dto;

import com.example.demo.base.enums.LanguageCode;
import com.example.demo.base.enums.Status;

import java.time.LocalDateTime;
import java.util.List;

public record CourseListDto(
        Long courseId,
        String courseName,
        Status status,
        Long price,
        LanguageCode languageCode,
        String description,
        LocalDateTime createdAt,

        Long userId,
        String creatorName,

        Double avgStar,           // 평균 별점 (리뷰 없으면 null)
        Long reviewCount,         // 리뷰 개수 (리뷰 없으면 0)
        Long entitledUserCount,   // 수강권한 보유자 수 (없으면 0)

        Boolean isWished,

        PresignedAttachmentDto thumbnail,
        AttachmentMetaDto introVideo,

        List<SectionDto> sections,
        List<String> learningSkills
) {}
