package com.example.demo.domain.auth.dto;

import com.example.demo.base.enums.ROLE;

import java.time.LocalDate;

public record AdditionalInfo(
        String addressDetail,
        String address,
        String nickname,
        LocalDate birth,
        ROLE[] role
) {
}
