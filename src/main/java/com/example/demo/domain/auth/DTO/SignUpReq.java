package com.example.demo.domain.auth.DTO;

import com.example.demo.domain.auth.entity.AuthUser;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.entity.UserConsent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Builder
public record SignUpReq (

    @NotBlank(message = "아이디는 필수입니다.")
    String loginId,

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Pattern(
            regexp = "^(?=.*[a-zA-Z])(?=.*[0-9])(?=.*[!@#$%^&*?_.,]).{8,20}$",
            message = "비밀번호는 영문, 숫자, 특수문자를 포함하여 8~20자여야 합니다."
    )
    String password,

    @NotBlank(message = "닉네임은 필수입니다.")
    String nickname,

    @NotNull(message = "생년월일은 필수입니다.")
    LocalDate birth,

    String address,
    String addressDetail,

    // 약관 동의
    List<PolicyConsentDto> consentDtos
) {
    public record PolicyConsentDto (
        @NotNull Long policyId,
        @NotNull Boolean agreed
    ){}
}