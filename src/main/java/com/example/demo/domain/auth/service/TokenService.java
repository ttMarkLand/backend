package com.example.demo.domain.auth.service;


import com.example.demo.base.config.CookieProperties;
import com.example.demo.base.config.JwtProperties;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;


@Service
@RequiredArgsConstructor
public class TokenService {
    //Random 클래스에는 48 비트만 있는 반면, SecureRandom은 최대 128 비트를 포함 할 수 있다.
    private final CookieProperties cookieProps;
    private final SecureRandom secureRandom = new SecureRandom();
    private final JwtProperties jwtProperties;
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

    public ResponseCookie createRefreshCookie(String opaque, boolean rememberMe) {
        // 쿠키의 Max-Age는 '초(seconds)' 단위이므로, ms를 1000으로 나누어 줍니다.
        // 자동 로그인이 아닐 경우 브라우저 종료 시 삭제되도록 -1 (세션 쿠키)로 설정합니다.
        long maxAgeSeconds = rememberMe ?
                (jwtProperties.getAutoLoginExpirationMs() / 1000) : -1;

        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(cookieProps.getRefreshName(), opaque)
                .httpOnly(cookieProps.isHttpOnly())
                .secure(cookieProps.isSecure())
                .path(cookieProps.getPath())
                .maxAge(maxAgeSeconds);

        if (cookieProps.getDomain() != null && !cookieProps.getDomain().isBlank()) {
            builder.domain(cookieProps.getDomain());
        }

        if (cookieProps.getSameSite() != null && !cookieProps.getSameSite().isBlank()) {
            builder.sameSite(cookieProps.getSameSite());
        }

        return builder.build();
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

    public LocalDateTime computeRefreshExpiresAt(LocalDateTime now, boolean rememberMe) {
        long expirationMs = rememberMe ?
                jwtProperties.getAutoLoginExpirationMs() :
                jwtProperties.getRefreshTokenExpirationMs();

        // 현재 시간에 ms 단위만큼 더해서 반환
        return now.plus(expirationMs, ChronoUnit.MILLIS);
    }

    private String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

}
