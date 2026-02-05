package com.example.demo.domain.auth.service;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.domain.auth.entity.PendingSocialAuth;
import com.example.demo.domain.auth.repository.PendingSocialAuthRepository;
import com.example.demo.domain.user.DTO.Oauth2UserInfoReq;
import com.example.demo.domain.user.DTO.SignUpReq;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class PendingSocialAuthService {
    private final PendingSocialAuthRepository socialAuthRepository;

    @Value("${app.social.pending-ttl-seconds:600}")
    private long ttlSeconds;

    private static final SecureRandom RNG = new SecureRandom();

    @Transactional
    public String createPending(Oauth2UserInfoReq info){
        String raw = newRawToken();
        String hash = sha256Hex(raw);

        PendingSocialAuth p = new PendingSocialAuth();
        p.setTokenHash(hash);
        p.setProvider(OAuthProvider.valueOf(info.provider()));                 // enum 쓰는 버전 기준
        p.setProviderUserId(info.providerUserId());
        p.setProviderEmail(info.email());               // null 가능
        p.setName(info.name());
        p.setExpiresAt(LocalDateTime.now().plusSeconds(ttlSeconds));

        socialAuthRepository.save(p);
        return raw;



    }

    @Transactional(readOnly = true)
    public PendingSocialAuth getValid(String rawToken) {
        String hash = sha256Hex(rawToken);
        PendingSocialAuth p = socialAuthRepository.findByTokenHash(hash)
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));

        LocalDateTime now = LocalDateTime.now();
        if (p.isUsed()) throw new IllegalStateException("Token already used");
        if (p.isExpired(now)) throw new IllegalStateException("Token expired");

        return p;
    }

    @Transactional
    public void markUsed(PendingSocialAuth p) {
        p.setUsedAt(LocalDateTime.now());
        socialAuthRepository.save(p);
    }

    private String newRawToken() {
        byte[] b = new byte[32]; // 256-bit
        RNG.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private String sha256Hex(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(64);
            for (byte x : dig) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }

}
