package com.example.demo.domain.auth.service;


import com.example.demo.base.config.CookieProperties;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;


@Service
@RequiredArgsConstructor
public class TokenService {
    //Random 클래스에는 48 비트만 있는 반면, SecureRandom은 최대 128 비트를 포함 할 수 있다.
    private final CookieProperties cookieProps;
    private final SecureRandom secureRandom = new SecureRandom();

    // Opaque는 불투명 토큰 <-> JWT는 투명 토큰
    public String createRefreshOpaque() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String hashRefresh(String refreshOpaque) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(refreshOpaque.getBytes(StandardCharsets.UTF_8));
            return toHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    public ResponseCookie createRefreshCookie(String refreshToken) {
        return ResponseCookie.from(cookieProps.getRefreshName(), refreshToken)
                .httpOnly(cookieProps.isHttpOnly())
                .secure(cookieProps.isSecure())
                .path(cookieProps.getPath() != null ? cookieProps.getPath() : "/")
                .maxAge(Duration.ofDays(cookieProps.getRefreshTtlDays()))
                .sameSite(cookieProps.getSameSite() != null ? cookieProps.getSameSite() : "Lax")
                .build();

    }

    public ResponseCookie createLogoutCookie() {
        return ResponseCookie.from(cookieProps.getRefreshName(), "")
                .httpOnly(cookieProps.isHttpOnly())
                .secure(cookieProps.isSecure())
                .path(cookieProps.getPath() != null ? cookieProps.getPath() : "/")
                .maxAge(0) // 즉시 만료
                .sameSite(cookieProps.getSameSite() != null ? cookieProps.getSameSite() : "Lax")
                .build();
        // .getDomain은 사용하면 사용
    }

    public LocalDateTime computeRefreshExpiresAt(LocalDateTime now) {
        return now.plusDays(cookieProps.getRefreshTtlDays());
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

}
