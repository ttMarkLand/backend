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

        PresignedAttachmentDto thumbnail,
        AttachmentMetaDto introVideo,

        List<SectionDto> sections,
        List<String> learningSkills
) {}
