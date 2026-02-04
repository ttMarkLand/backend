package com.example.demo.domain.course.dto;


import com.example.demo.base.enums.LanguageCode;
import com.example.demo.base.enums.Status;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

public record CourseApprovalItemDto(
        Long courseId,
        String courseName,
        Status status,
        Long price,
        LanguageCode languageCode,
        String description,
        LocalDateTime createdAt,

        Long userId,
        String creatorName,

        PresignedAttachmentDto thumbnail,   // ✅ URL 포함(초기 표시)
        AttachmentMetaDto introVideo,       // ✅ 메타만(클릭 시 presign)

        List<SectionDto> sections,
        List<String> learningSkills
) {}
