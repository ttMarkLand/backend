package com.example.demo.domain.auth.DTO;

import jakarta.validation.constraints.*;

// 이메일만 받는 Dto
public record EmailRequest(
        @NotBlank @Email String email
) { }
