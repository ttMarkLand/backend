package com.example.demo.domain.auth.dto;

import com.example.demo.base.enums.OAuthProvider;

public record SocialPendingRes(
        OAuthProvider provider,
        String providerEmail,
        String name,
        boolean emailExists
) {
}

