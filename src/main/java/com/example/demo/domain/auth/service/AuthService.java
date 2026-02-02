package com.example.demo.domain.auth.service;

import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.DTO.SignUpReq;
import com.example.demo.domain.auth.JWT.JWTTokenProvider;
import com.example.demo.domain.auth.controller.AuthController;
import com.example.demo.domain.auth.entity.AuthSession;
import com.example.demo.domain.auth.entity.AuthUser;
import com.example.demo.domain.auth.repository.AuthSessionRepository;
import com.example.demo.domain.auth.repository.AuthUserRepository;
import com.example.demo.domain.auth.repository.UserRolesRepository;
import com.example.demo.domain.policy.entity.Policy;
import com.example.demo.domain.policy.repository.PolicyRepository;
import com.example.demo.domain.user.entity.UserConsent;
import com.example.demo.domain.user.repository.UserConsentRepository;
import com.example.demo.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.demo.domain.user.entity.User;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthUserRepository authUserRepository;
    private final AuthSessionRepository authSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final JWTTokenProvider jwtTokenProvider;
    private final UserRolesRepository userRolesRepository;
    private final UserRepository userRepository;
    private final UserConsentRepository userconsentRepository;
    private final PolicyRepository policyRepository;
    private static final Set<String> MANDATORY_POLICY_TYPES = Set.of(
            "TERMS_OF_SERVICE", // 서비스 이용약관
            "PRIVACY_POLICY"    // 개인정보 처리방침
    );
    @Transactional
    public AuthResult login(String loginId, String password) {
        var authUser = authUserRepository.findByLoginId(loginId)
                .orElseThrow(this::unauthorized);

        if (authUser.getPasswordHash() == null || !passwordEncoder.matches(password, authUser.getPasswordHash())) {
            throw unauthorized();
        }

        Long userId = authUser.getUserId();

        User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        user.setLastLoginAt(LocalDateTime.now());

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

    @Transactional
    public String signUp(SignUpReq req) {
        var now = LocalDateTime.now();
        //약관 동의 처리
        // 1. 요청된 약관 ID 중복 제거 및 추출
        var consentDtos = req.getConsentDtos();
        Map<Long, SignUpReq.PolicyConsentDto> uniqueConsentMap =
                consentDtos.stream().collect(Collectors.toMap(
                        SignUpReq.PolicyConsentDto::getPolicyId,
                        dto -> dto,
                        (a, b) -> b // 중복이면 마지막 값 사용
                ));

        var uniqueConsents = new ArrayList<>(uniqueConsentMap.values());
        var policyIds = uniqueConsents.stream().map(SignUpReq.PolicyConsentDto::getPolicyId).toList();
        // 2. DB에서 약관 조회
        var policies = policyRepository.findAllById(policyIds);

        //존재 하지 않는 약관
        if (policies.size() != policyIds.size()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "존재하지 않는 약관이 포함되어 있습니다.");
        }
        var policyMap = policies.stream()
                .collect(java.util.stream.Collectors.toMap(Policy::getId, p -> p));
        // 약관 유효성 및 필수 동의여부

        Set<String> agreedMandatoryTypes = new HashSet<>();
        for (var dto : uniqueConsents) {
            Policy p = policyMap.get(dto.getPolicyId());

            // A. 발행 상태 및 기간 확인
            if (!"PUBLISHED".equals(p.getStatus())) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "발행되지 않은 약관입니다: " + p.getType());
            }
            if (p.getEffectiveAt() == null || p.getEffectiveAt().isAfter(now)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "아직 시행되지 않은 약관입니다: " + p.getType());
            }

            // B. 유저가 '동의(true)' 했는지 확인하여 필수 약관 체크리스트에 추가
            if (Boolean.TRUE.equals(dto.getAgreed())) {
                if (MANDATORY_POLICY_TYPES.contains(p.getType())) {
                    agreedMandatoryTypes.add(p.getType());
                }
            }
        }

        // 필수 약관 목록(MANDATORY)에 있는 모든 타입이 유저 동의 목록(agreed)에 있는지 확인
        if (!agreedMandatoryTypes.containsAll(MANDATORY_POLICY_TYPES)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "필수 약관에 모두 동의해야 합니다.");
        }
        //유저 정보
        User user = User.builder()
                .nickname(req.getNickname())
                .birth(req.getBirth())
                .address(req.getAddress())
                .addressDetail(req.getAddressDetail())
                .build();
        User savedUser = userRepository.save(user);


        var consentEntities = uniqueConsents.stream()
                .map(dto -> {
                    Policy p = policyMap.get(dto.getPolicyId());
                    boolean agreed = dto.getAgreed();

                    return UserConsent.builder()
                            .user_id(savedUser.getId())
                            .policy_id(p.getId())
                            .status(agreed)
                            .given_at(agreed ? now : null)
                            .revoked_at(null)
                            .build();
                })
                .toList();

        userconsentRepository.saveAll(consentEntities);


        //유저 로그인 정보
        AuthUser authUser = AuthUser.builder()
                .user(savedUser)
                .loginId(req.getLoginId())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .passwordChangedAt(now)
                .build();
        authUserRepository.save(authUser);
        return req.getNickname();
    }

    public void PasswordChange(AuthController.ChangeReq req, Long id) {
        AuthUser user = authUserRepository.findByUserId(id).orElseThrow(()-> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if(!req.changePw().equals( req.repeat())){
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        user.setPasswordHash(passwordEncoder.encode(req.changePw()));

    }

    public void ConfirmId(AuthController.ConfirmId id) {

    }


    public record AuthResult(String accessToken, String refreshOpaque) {}

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }


}
