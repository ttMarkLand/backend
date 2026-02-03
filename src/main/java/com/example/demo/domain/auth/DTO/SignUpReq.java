package com.example.demo.domain.auth.DTO;

import com.example.demo.domain.auth.entity.AuthUser;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.entity.UserConsent;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignUpReq {
    private String loginId;
    private String password;
    private String nickname;
    private LocalDate birth;
    private String address;
    private String addressDetail;

    // 약관 동의
    private List<PolicyConsentDto> consentDtos;

    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor

    public static class PolicyConsentDto {
        private Long policyId;
        private Boolean agreed;
    }




}
