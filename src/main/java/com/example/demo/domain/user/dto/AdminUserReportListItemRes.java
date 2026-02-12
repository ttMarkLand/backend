package com.example.demo.domain.user.dto;

import java.time.LocalDateTime;

// 유저 관리자 신고이력관리 목록 화면 필드 조합
public record AdminUserReportListItemRes(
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
        LocalDateTime createdAt,
        LocalDateTime handledAt,
        Long handledByAdminId
) {
}