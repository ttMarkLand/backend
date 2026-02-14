package com.example.demo.domain.report.dto;

public record CreateReportReq(
        String targetType,
        Long targetId,
        Long postId,
        Long courseId,

        String reason,
        String reasonDetail,
        String description,

        Boolean policyAgreed
) {}
