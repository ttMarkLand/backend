package com.example.demo.domain.course.dto.learning;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record LearningPlaybackRes(
        Long coursesCurriculumId,
        String presignedUrl,
        LocalDateTime expiresAt,
        Integer durationSec,
        Integer chunkSizeSec,
        Integer resumeLastSec,
        Double progressPercent,
        Boolean isCompleted,
        List<WatchedRangeRes> watchedRanges
) {}