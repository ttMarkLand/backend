package com.example.demo.domain.report.dto;

import java.time.LocalDateTime;

public record CreateReportRes(
        Long id,
        LocalDateTime createdAt
) {
    public static CreateReportRes of(Long id, LocalDateTime createdAt) {
        return new CreateReportRes(id, createdAt);
    }
}
