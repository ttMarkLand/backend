package com.example.demo.domain.user.dto;

import java.time.LocalDate;

public record UserProfile(
        Long userId,
        String nickname,
        String address,
        String addressDetail,
        LocalDate birth


) {

}
