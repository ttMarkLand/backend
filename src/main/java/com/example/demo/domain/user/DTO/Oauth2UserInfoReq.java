package com.example.demo.domain.user.DTO;

import com.example.demo.base.enums.OAuthProvider;

public record Oauth2UserInfoReq(
        OAuthProvider provider,
        String providerUserId,
        String email,
        boolean emailVerified,
        String name
) {
}
