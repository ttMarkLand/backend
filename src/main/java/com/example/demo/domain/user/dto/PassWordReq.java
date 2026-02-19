package com.example.demo.domain.user.dto;

public record PassWordReq(
        Long userId,
        String Password,
        String currentPassword
) {
}
