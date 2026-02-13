package com.example.demo.domain.user.dto;

// 관리자 신고 처리 요청 바디용 dto
public record AdminUserReportHandleReq(
        String status,
        String adminMemo,
        String actionType,
        Long actionRefId
) {
}
