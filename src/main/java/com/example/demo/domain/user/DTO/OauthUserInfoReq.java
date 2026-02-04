package com.example.demo.domain.user.DTO;

public record OauthUserInfoReq(
        String provider,
        String providerUserId,
        String email,
        boolean emailVerified,
        String name,
        String imageURL
) {}
