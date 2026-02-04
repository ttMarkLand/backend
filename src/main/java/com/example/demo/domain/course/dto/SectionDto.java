package com.example.demo.domain.course.dto;

import java.util.List;

public record SectionDto(
        Long sectionId,
        String title,
        Long sortOrder,
        List<CurriculumDto> curriculums
) {}
