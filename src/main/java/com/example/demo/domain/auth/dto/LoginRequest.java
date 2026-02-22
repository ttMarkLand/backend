package com.example.demo.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class LoginRequest {
    @NotBlank
    private String email;

    @NotBlank
    private String password;

    // ✅ 프론트엔드에서 보내줄 자동 로그인 여부 (기본값 false)
    private boolean rememberMe = false;
}