package com.example.demo.domain.auth.dto;

import java.util.List;

public record SocialCompleteReq(
        String token,
        AdditionalInfo additionalInfo,
        List<SignUpReq.PolicyConsentDto> consentDtos
) {
}


