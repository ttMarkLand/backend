package com.example.demo.domain.user.dto;

import com.example.demo.base.enums.ReasonCode;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AdminUserRestrictReq(
        @NotNull
        ReasonCode sanctionType,

        @NotNull
        @Min(1)
        Integer durationDays,

        String reason
) {}
