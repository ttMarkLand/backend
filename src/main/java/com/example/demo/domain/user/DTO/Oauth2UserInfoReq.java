package com.example.demo.domain.user.DTO;

public record Oauth2UserInfoReq(
        String provider,
        String providerUserId,
        String email,
        boolean emailVerified,
        String name
) {}
