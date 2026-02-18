package com.example.demo.domain.user.dto;

import com.example.demo.base.enums.ReasonCode;

// 관리자 신고 처리 요청 바디용 dto
public record AdminUserReportHandleReq(
        String status,
        String adminMemo,
        String actionType,
        Long actionRefId,
        RestrictionPayload restriction
) {
    public record RestrictionPayload(
            // 제한/정지 등 제재 타입 (ex: LIMITED, SUSPENDED ...)
            ReasonCode sanctionType,
            // 관리자 사유(비어있으면 서버에서 무시 가능)
            String reason,
            // 기간(일). AdminUserRestrictionService.restrict()가 durationDays 기반으로 expiredAt 계산 중이라
            // 현재는 expiresAt 대신 durationDays로 통일.
            Long durationDays
    ) { }
}
