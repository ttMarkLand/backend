package com.example.demo.domain.user.dto;

import com.example.demo.base.enums.ReasonCode;

import java.time.LocalDateTime;

public record AdminUserSanctionListItemRes(
        Long userId,
        String nickname,
        ReasonCode sanctionType,
        LocalDateTime startedAt,
        LocalDateTime expiredAt,
        LocalDateTime releasedAt,
        String reason
) {}
