package com.example.demo.domain.course.dto.learning;

import lombok.Builder;

import java.util.List;

@Builder
public record LearningCoursePageRes(
        Long courseId,
        String courseTitle,
        Integer totalUnitsCount,
        List<LearningChapterRes> chapters
) {}
