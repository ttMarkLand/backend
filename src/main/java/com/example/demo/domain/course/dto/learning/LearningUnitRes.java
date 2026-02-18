package com.example.demo.domain.course.dto.learning;

import com.example.demo.base.enums.LearningUnitStatus;
import lombok.Builder;

@Builder
public record LearningUnitRes(
        Long coursesCurriculumId,
        String title,
        Long sortOrder,
        Integer durationSec,              // 없으면 null 허용(하지만 청크 기반 완료하려면 결국 필요)
        LearningUnitStatus status,
        Integer lastPositionSec,
        Boolean isCompleted
) {}