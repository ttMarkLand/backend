package com.example.demo.domain.user.dto;

import java.time.LocalDateTime;

// 관리자 신고 목록 조회 검색/필터 조건
public record AdminUserReportSearchCond(
        String status,
        Long reporterId,
        Long targetId,
        Long postId,
        Long courseId,
        String q,
        LocalDateTime from,
        LocalDateTime to
) {
}
