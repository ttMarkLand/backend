package com.example.demo.domain.user.dto;

import com.example.demo.base.enums.ReasonCode;

import java.time.LocalDateTime;

// 관리자 -> 유저 제재 및 기간 연장 응답
// UI 즉시 갱신 -> 이전 만료일/새 만료일 + 현재 제재 타입 반환
public record AdminUserSanctionRes(
        ReasonCode sanctionType,
        LocalDateTime previousExpiredAt,
        LocalDateTime newExpiredAt,
        String reason
) {}
