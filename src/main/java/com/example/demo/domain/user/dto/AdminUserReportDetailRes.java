package com.example.demo.domain.user.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AdminUserReportDetailRes(
        Long reportId,
        String status,

        Long reporterId,
        String reporterNickname,

        Long targetId,
        String targetNickname,

        Long postId,
        Long courseId,

        String reason,
        String reasonDetail,
        String description,

        boolean policyAgreed,
        LocalDateTime policyAgreedAt,

        String createdIp,
        String userAgent,

        LocalDateTime createdAt,

        LocalDateTime handledAt,
        Long handledByAdminId,
        String adminMemo,
        String actionType,
        Long actionRefId,

        List<EvidenceItem> evidences
) {
    public record EvidenceItem(
            Long evidenceId,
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
    }
}
