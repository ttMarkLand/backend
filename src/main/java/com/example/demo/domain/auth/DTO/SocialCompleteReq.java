package com.example.demo.domain.auth.DTO;

import java.time.LocalDate;
import java.util.List;

public record SocialCompleteReq(
        String token,
        AdditionalInfo additionalInfo,
        List<SignUpReq.PolicyConsentDto> consentDtos
) {
}


