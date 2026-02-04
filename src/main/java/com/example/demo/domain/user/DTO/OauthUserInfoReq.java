package com.example.demo.domain.user.DTO;

public record OauthUserInfoReq(
        String provider,
        String providerUserId,
        String email,
        String name,
        String linkedAt
) {}
