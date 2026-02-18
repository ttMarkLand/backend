package com.example.demo.domain.course.dto.learning;

import com.example.demo.base.enums.LearningProgressEventType;
import jakarta.validation.constraints.*;
import lombok.Builder;

@Builder
public record LearningProgressUpdateReq(
        @NotNull @Min(0) Integer positionSec,
        LearningProgressEventType eventType,
        Double playbackRate,
        Long clientEpochMs
) {}
