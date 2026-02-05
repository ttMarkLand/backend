package com.example.demo.domain.auth.DTO;

import java.time.LocalDate;

public record SocialCompleteReq(
        String token,
        AdditionalInfo additionalInfo

) {}


