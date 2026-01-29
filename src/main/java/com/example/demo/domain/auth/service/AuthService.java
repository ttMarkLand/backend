package com.example.demo.domain.auth.service;

import com.example.demo.domain.auth.JWT.JWTTokenProvider;
import com.example.demo.domain.auth.entity.AuthSession;
import com.example.demo.domain.auth.repository.AuthSessionRepository;
import com.example.demo.domain.auth.repository.AuthUserRepository;
import com.example.demo.domain.auth.repository.UserRolesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthUserRepository authUserRepository;
    private final AuthSessionRepository authSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final JWTTokenProvider jwtTokenProvider;
    private final UserRolesRepository userRolesRepository;

    @Transactional
    public AuthResult login(String loginId, String password) {
        var authUser = authUserRepository.findByLoginId(loginId)
                .orElseThrow(this::unauthorized);

        if (authUser.getPasswordHash() == null || !passwordEncoder.matches(password, authUser.getPasswordHash())) {
            throw unauthorized();
        }

        Long userId = authUser.getUserId();

        List<String> roles = userRolesRepository.findRoleCodesByUserId(userId);
        String access = jwtTokenProvider.createAccessToken(userId, roles);


        String refreshOpaque = tokenService.createRefreshOpaque();
        String refreshHash = tokenService.hashRefresh(refreshOpaque);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = tokenService.computeRefreshExpiresAt(now);

        AuthSession session = new AuthSession();
        session.setUserId(userId);
        session.setRefreshHash(refreshHash);
        session.setExpiresAt(expiresAt);
        session.setCreatedAt(now);

        authSessionRepository.save(session);

        return new AuthResult(access, refreshOpaque);
    }

    @Transactional
    public AuthResult refresh(String refreshOpaque) {
        if (refreshOpaque == null || refreshOpaque.isBlank()) throw unauthorized();

        String presentedHash = tokenService.hashRefresh(refreshOpaque);

        var session = authSessionRepository.findByRefreshHash(presentedHash)
                .orElseThrow(this::unauthorized);

        LocalDateTime now = LocalDateTime.now();

        // 만료
        if (session.getExpiresAt() != null && session.getExpiresAt().isBefore(now)) {
            throw unauthorized();
        }

        // 재사용 탐지(이미 revoked 된 refresh가 들어옴)
        if (session.getRevokedAt() != null) {
            authSessionRepository.revokeAllActiveByUserId(session.getUserId(), now);
            throw unauthorized();
        }

        // 정상 → rotation
        String newOpaque = tokenService.createRefreshOpaque();
        String newHash = tokenService.hashRefresh(newOpaque);
        LocalDateTime newExpiresAt = tokenService.computeRefreshExpiresAt(now);

        session.setRevokedAt(now);
        session.setReplacedByHash(newHash);
        session.setLastUsedAt(now);
        authSessionRepository.save(session);

        AuthSession newSession = new AuthSession();
        newSession.setUserId(session.getUserId());
        newSession.setRefreshHash(newHash);
        newSession.setExpiresAt(newExpiresAt);
        newSession.setCreatedAt(now);
        authSessionRepository.save(newSession);

        List<String> roles = userRolesRepository.findRoleCodesByUserId(session.getUserId());
        String access = jwtTokenProvider.createAccessToken(session.getUserId(), roles);

        return new AuthResult(access, newOpaque);
    }

    @Transactional
    public void logout(String refreshOpaque) {
        if (refreshOpaque == null || refreshOpaque.isBlank()) return;

        String hash = tokenService.hashRefresh(refreshOpaque);

        authSessionRepository.findByRefreshHash(hash).ifPresent(s -> {
            if (s.getRevokedAt() == null) {
                s.setRevokedAt(LocalDateTime.now());
                authSessionRepository.save(s);
            }
        });
    }

    public record AuthResult(String accessToken, String refreshOpaque) {}

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }


}
