package com.example.demo.domain.course.dto;

import java.util.List;

public record CurriculumDto(
        Long curriculumId,
        String title,
        Long sortOrder,
        List<AttachmentMetaDto> materials
) {}
