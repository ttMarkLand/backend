package com.example.demo.domain.auth.DTO;

import java.time.LocalDate;

public record AdditionalInfo(
            String addressDetail,
            String address,
            String nickname,
            LocalDate birth
    ){}
