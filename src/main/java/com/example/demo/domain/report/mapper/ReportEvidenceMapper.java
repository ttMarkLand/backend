package com.example.demo.domain.report.mapper;

import com.example.demo.domain.report.entity.UserReportEvidence;

import java.time.LocalDateTime;

public final class ReportEvidenceMapper {

    private ReportEvidenceMapper() {
    }

    public static UserReportEvidence toEntity(
            Long reportId,
            String targetType,
            Long targetId,
            Long authorId,
            String authorNickname,
            String contentTitle,
            String contentText,
            String contentUrl,
            String attachmentsJson,
            LocalDateTime createdAt
    ) {
        return UserReportEvidence.of(
                reportId, targetType, targetId,
                authorId, authorNickname,
                contentTitle, contentText, contentUrl,
                attachmentsJson, createdAt
        );
    }
}
