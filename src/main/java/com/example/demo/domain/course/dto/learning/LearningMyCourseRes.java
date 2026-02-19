package com.example.demo.domain.course.dto.learning;

import com.example.demo.base.enums.LanguageCode;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record LearningMyCourseRes(
        Long courseId,
        String courseTitle,
        LanguageCode languageCode,
        String teacherName,
        Long price,
        Integer totalUnitsCount,
        Integer completedUnitsCount,
        Integer progressPct,
        LocalDateTime lastStudiedAt,
        Integer totalDurationSec,
        String thumbnailUrl,
        LocalDateTime thumbnailExpiresAt
) {}
