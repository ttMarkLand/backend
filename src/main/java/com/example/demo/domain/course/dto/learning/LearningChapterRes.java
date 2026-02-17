package com.example.demo.domain.course.dto.learning;

import lombok.Builder;

import java.util.List;

@Builder
public record LearningChapterRes(
        Long courseSectionId,
        String title,
        Long sortOrder,
        List<LearningUnitRes> units
) {}
