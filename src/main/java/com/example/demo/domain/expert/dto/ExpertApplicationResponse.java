package com.example.demo.domain.expert.dto;

import com.example.demo.base.enums.Status;
import java.time.LocalDateTime;

public record ExpertApplicationResponse(
        Long id,
        Status status,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt
) {}
