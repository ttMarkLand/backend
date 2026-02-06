package com.example.demo.domain.auth.DTO;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.base.enums.ROLE;

import java.time.LocalDate;

public record AdditionalInfo(
        String addressDetail,
        String address,
        String nickname,
        LocalDate birth,
        ROLE role
) {
}
