package com.example.demo.domain.auth.DTO;

import jakarta.validation.constraints.*;

// 이메일이랑 인증코드 함께 받는 Dto
public record VerifyAndResetReq(
        @NotBlank @Email String email,
        @NotBlank String code
) { }
