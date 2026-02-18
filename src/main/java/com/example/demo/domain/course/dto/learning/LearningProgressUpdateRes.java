package com.example.demo.domain.course.dto.learning;

import lombok.Builder;

import java.util.List;

@Builder
public record LearningProgressUpdateRes(
        Integer resumeLastSec,
        Double progressPercent,
        Boolean isCompleted,
        List<WatchedRangeRes> watchedRanges
) {}
