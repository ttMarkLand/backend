package com.example.demo.domain.auth.service;

import com.example.demo.base.enums.ROLE;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.JWT.CustomUserDetails;
import com.example.demo.domain.auth.JWT.JWTTokenProvider;
import com.example.demo.domain.auth.controller.AuthController;
import com.example.demo.domain.auth.dto.SignUpReq;
import com.example.demo.domain.auth.dto.SocialCompleteReq;
import com.example.demo.domain.auth.entity.*;
import com.example.demo.domain.auth.repository.AuthSessionRepository;
import com.example.demo.domain.auth.repository.EmailVerificationRepository;
import com.example.demo.domain.auth.repository.RolesRepository;
import com.example.demo.domain.auth.repository.UserRolesRepository;
import com.example.demo.domain.policy.entity.Policy;
import com.example.demo.domain.policy.repository.PolicyRepository;
import com.example.demo.domain.user.dto.UserInsertReq;
import com.example.demo.domain.user.entity.UserConsent;
import com.example.demo.domain.user.repository.UserConsentRepository;
import com.example.demo.domain.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.domain.user.entity.User;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthSessionRepository authSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final JWTTokenProvider jwtTokenProvider;
    private final UserRolesRepository userRolesRepository;
    private final UserRepository userRepository;
    private final UserConsentRepository userconsentRepository;
    private final RolesRepository rolesRepository;
    private final PolicyRepository policyRepository;
    private final JavaMailSender mailSender;
    private final EmailVerificationRepository verificationRepository;

    @Transactional
    public IssueResult issueToken(Long userid, boolean rememberMe) {
        User user = userRepository.findById(userid)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        List<String> roles = userRolesRepository.findRoleCodesByUserId(userid);
        String provider = user.getProvider() != null ? user.getProvider().name() : "LOCAL";
        String accessToken = jwtTokenProvider.createAccessToken(userid, roles, user.getNickname(), provider);

        String refreshOpaque = tokenService.createRefreshOpaque();
        String refreshHash = tokenService.hashRefresh(refreshOpaque);

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime expiresAt = tokenService.computeRefreshExpiresAt(now, rememberMe);

        AuthSession authSession = AuthSession.builder()
                .userId(userid)
                .refreshHash(refreshHash)
                .expiresAt(expiresAt)
                .createdAt(now)
                .build();
        authSessionRepository.save(authSession);

        ResponseCookie refreshCookie = tokenService.createRefreshCookie(refreshOpaque, rememberMe);

        return new IssueResult(accessToken, refreshCookie);
    }

    public Claims parseAndValidateToken(String token) {
        try {
            return jwtTokenProvider.parseAndValidate(token);
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            throw new IllegalArgumentException("토큰 만료");
        } catch (io.jsonwebtoken.security.SignatureException e) {
            throw new IllegalArgumentException("서명 불일치(secret mismatch)");
        } catch (io.jsonwebtoken.JwtException e) {
            throw new IllegalArgumentException("JWT 형식 오류");
        }
    }

    public CustomUserDetails loadCustomUserDetails(Long userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));

        return new CustomUserDetails(user, authorities);
    }

    @Transactional
    public IssueResult login(String loginId, String password, boolean rememberMe) {
        var authUser = userRepository.findByEmail(loginId)
                .orElseThrow(this::unauthorized);

        if (authUser.getPassword() == null || !passwordEncoder.matches(password, authUser.getPassword())) {
            throw unauthorized();
        }

        User user = userRepository.findById(authUser.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        user.setLastLoginAt(LocalDateTime.now());

        return issueToken(authUser.getId(), rememberMe);
    }

    @Transactional
    public IssueResult refresh(String refreshOpaque) {
        if (refreshOpaque == null || refreshOpaque.isBlank())
            throw unauthorized();

        String presentedHash = tokenService.hashRefresh(refreshOpaque);
        var session = authSessionRepository.findByRefreshHash(presentedHash)
                .orElseThrow(this::unauthorized);
        LocalDateTime now = LocalDateTime.now();

        if (session.getExpiresAt() != null && session.getExpiresAt().isBefore(now)) {
            throw unauthorized();
        }

        if (session.getRevokedAt() != null) {
            authSessionRepository.revokeAllActiveByUserId(session.getUserId(), now);
            throw unauthorized();
        }

        boolean isRememberMe = false;
        if (session.getCreatedAt() != null && session.getExpiresAt() != null) {
            long daysBetween = ChronoUnit.DAYS.between(session.getCreatedAt(), session.getExpiresAt());
            isRememberMe = daysBetween > 1;
        }

        String newOpaque = tokenService.createRefreshOpaque();
        String newHash = tokenService.hashRefresh(newOpaque);

        session.setRevokedAt(now);
        session.setLastUsedAt(now);
        session.setReplacedByHash(newHash);
        authSessionRepository.save(session);

        User user = userRepository.findById(session.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        List<String> roles = userRolesRepository.findRoleCodesByUserId(user.getId());
        String provider = user.getProvider() != null ? user.getProvider().name() : "LOCAL";
        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), roles, user.getNickname(), provider);

        AuthSession newSession = new AuthSession();
        newSession.setUserId(session.getUserId());
        newSession.setRefreshHash(newHash);

        newSession.setExpiresAt(tokenService.computeRefreshExpiresAt(now, isRememberMe));
        newSession.setCreatedAt(now);
        authSessionRepository.save(newSession);

        ResponseCookie refreshCookie = tokenService.createRefreshCookie(newOpaque, isRememberMe);

        return new IssueResult(accessToken, refreshCookie);
    }

    @Transactional
    public ResponseCookie logout(String refreshOpaque) {
        if (refreshOpaque != null && !refreshOpaque.isBlank()) {
            String hash = tokenService.hashRefresh(refreshOpaque);
            authSessionRepository.findByRefreshHash(hash).ifPresent(s -> {
                if (s.getRevokedAt() == null) {
                    s.setRevokedAt(LocalDateTime.now());
                    authSessionRepository.save(s);
                }
            });
        }
        return tokenService.createLogoutCookie();
    }

    @Transactional
    public String signUp(SignUpReq req) {

        if (userRepository.existsByEmail(req.email())) {
            throw new BusinessException(ErrorCode.CONFLICT, "이미 존재하는 이메일입니다.");
        }

        if (userRepository.existsByNickname(req.nickname())) {
            throw new BusinessException(ErrorCode.CONFLICT, "이미 존재하는 닉네임입니다.");
        }

        User user = UserInsertReq.fromUser(req.email(), req.address(), req.addressDetail(), req.nickname(),
                passwordEncoder.encode(req.password()), req.birth());
        user.setStatus("ACTIVE");
        User savedUser = userRepository.save(user);

        Roles reqRole = rolesRepository.findByCode(ROLE.ROLE_USER)
                .orElseThrow(() -> new BusinessException(ErrorCode.VALIDATION_ERROR));
        UserRoles userRoles = UserRoles.builder()
                .user(savedUser)
                .role(reqRole)
                .build();
        userRolesRepository.save(userRoles);

        saveConsents(savedUser, req.consentDtos());

        return req.nickname();
    }

    @Transactional
    public IssueResult processSocialLogin(PendingSocialAuth pending, SocialCompleteReq req) {

        Optional<User> existingSocial = userRepository
                .findByProviderAndProviderUserId(pending.getProvider(), pending.getProviderUserId());

        if (existingSocial.isPresent()) {
            return issueToken(existingSocial.get().getId(), false);
        }

        if (pending.getProviderEmail() != null && !pending.getProviderEmail().isBlank()) {
            boolean emailExists = userRepository.existsByEmail(pending.getProviderEmail());
            if (emailExists) {
                throw new BusinessException(ErrorCode.CONFLICT,
                        "이미 존재하는 이메일입니다. 기존 방식으로 로그인하거나 계정 연결을 진행하세요.");
            }
        }

        User newUser = User.builder()
                .email(pending.getProviderEmail())
                .nickname(req.additionalInfo().nickname())
                .birth(req.additionalInfo().birth())
                .address(req.additionalInfo().address())
                .addressDetail(req.additionalInfo().addressDetail())
                .provider(pending.getProvider())
                .providerUserId(pending.getProviderUserId())
                .status("ACTIVE")
                .build();

        User savedUser = userRepository.save(newUser);

        ROLE[] rolesArr = req.additionalInfo().role();
        if (rolesArr == null || rolesArr.length == 0) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "role이 비어있습니다.");
        }

        for (ROLE r : rolesArr) {
            String roleCode = r.name();

            Roles role = rolesRepository.findByCode(r)
                    .orElseThrow(() -> new BusinessException(ErrorCode.VALIDATION_ERROR, "존재하지 않는 role: " + r));

            userRolesRepository.save(UserRoles.builder().user(savedUser).role(role).build());
        }

        saveConsents(savedUser, req.consentDtos());

        return issueToken(savedUser.getId(), false);
    }

    private void saveConsents(User user, List<SignUpReq.PolicyConsentDto> consentDtos) {
        if (consentDtos == null || consentDtos.isEmpty()) {
        }

        LocalDateTime now = LocalDateTime.now();

        Map<Long, Boolean> uniqueConsentMap = consentDtos.stream()
                .collect(Collectors.toMap(
                        SignUpReq.PolicyConsentDto::policyId,
                        SignUpReq.PolicyConsentDto::agreed,
                        (oldVal, newVal) -> newVal
                ));

        var policyIds = uniqueConsentMap.keySet().stream().toList();
        if (!policyIds.isEmpty()) {
            var policies = policyRepository.findAllById(policyIds);
            if (policies.size() != policyIds.size()) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "존재하지 않는 약관 ID가 포함되어 있습니다.");
            }
        }

        List<Policy> activePolicies = policyRepository.findActiveLatestByLocale("ko-KR", now);

        for (Policy p : activePolicies) {
            if (Boolean.TRUE.equals(p.getRequired())) {
                Boolean userAgreed = uniqueConsentMap.get(p.getId());
                if (!Boolean.TRUE.equals(userAgreed)) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "필수 약관에 동의해야 합니다: " + p.getType());
                }
            }
        }

        List<UserConsent> consentEntities = activePolicies.stream()
                .map(p -> {
                    boolean agreed = Boolean.TRUE.equals(uniqueConsentMap.get(p.getId()));
                    return UserConsent.builder()
                            .user(user)
                            .policy(p)
                            .consentType(p.getType())
                            .status(agreed)
                            .given_at(agreed ? now : null)
                            .build();
                })
                .toList();

        if (!consentEntities.isEmpty()) {
            userconsentRepository.saveAll(consentEntities);
        }
    }

    public void PasswordChange(AuthController.ChangeReq req, Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!req.changePw().equals(req.repeat())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
        }

        user.setPassword(passwordEncoder.encode(req.changePw()));
    }

    public void ConfirmId(AuthController.ConfirmId id) {

    }

    public boolean checkDup(String type, String value) {
        boolean exist = true;
        if ("email".equals(type)) {
            exist = userRepository.existsByEmail(value);
            return exist;
        } else if ("nickname".equals(type)) {
            exist = userRepository.existsByNickname(value);
            return exist;
        }
        return exist;
    }

    // ✅ 변경점: GlobalExceptionHandler가 의도대로 가로챌 수 있도록 BusinessException으로 수정
    private BusinessException unauthorized() {
        // ErrorCode.UNAUTHORIZED가 없다면 ErrorCode.BAD_REQUEST 등을 사용해도 무방합니다.
        return new BusinessException(ErrorCode.UNAUTHORIZED, "이메일 또는 비밀번호가 일치하지 않습니다.");
    }

    public record IssueResult(String accessToken, ResponseCookie refreshCookie) {
    }
}