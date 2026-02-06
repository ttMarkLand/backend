package com.example.demo.domain.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// 관리자 -> 유저 제재 기간 연장 요청
// 연장 요청에서 필요한 입력값의 스키마 + 검증만 책임
public record AdminUserSanctionExtendReq(
        @NotNull
        @Min(1) // 최소 1일
        @Max(3650) // 최대 10년
        Integer extendDays,
        String reason
) {}
