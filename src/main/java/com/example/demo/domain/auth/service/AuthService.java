//package com.example.demo.domain.auth.service;
//
//import com.example.demo.base.exception.BusinessException;
//import com.example.demo.base.exception.ErrorCode;
//import com.example.demo.domain.auth.DTO.SignUpReq;
//import com.example.demo.domain.auth.JWT.JWTTokenProvider;
//import com.example.demo.domain.auth.controller.AuthController;
//import com.example.demo.domain.auth.entity.AuthSession;
//import com.example.demo.domain.auth.repository.AuthSessionRepository;
//import com.example.demo.domain.auth.repository.AuthUserRepository;
//import com.example.demo.domain.auth.repository.EmailVerificationRepository;
//import com.example.demo.domain.auth.repository.UserRolesRepository;
//import com.example.demo.domain.policy.entity.Policy;
//import com.example.demo.domain.policy.repository.PolicyRepository;
//import com.example.demo.domain.user.DTO.UserInsertReq;
//import com.example.demo.domain.user.entity.UserConsent;
//import com.example.demo.domain.user.repository.UserConsentRepository;
//import com.example.demo.domain.user.repository.UserRepository;
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//import jakarta.annotation.PostConstruct;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseCookie;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.server.ResponseStatusException;
//import com.example.demo.domain.user.entity.User;
//
//import javax.crypto.SecretKey;
//import java.nio.charset.StandardCharsets;
//import java.time.LocalDateTime;
//import java.util.*;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class AuthService {
//
//    private final AuthUserRepository authUserRepository;
//    private final AuthSessionRepository authSessionRepository;
//    private final PasswordEncoder passwordEncoder;
//    private final TokenService tokenService;
//    private final JWTTokenProvider jwtTokenProvider;
//    private final UserRolesRepository userRolesRepository;
//    private final UserRepository userRepository;
//    private final UserConsentRepository userconsentRepository;
//    private final PolicyRepository policyRepository;
//    private final JavaMailSender mailSender;
//    private final EmailVerificationRepository verificationRepository;
//
//    @Value("${jwt.secret}") // application.yml의 설정값
//    private String secret;
//    private SecretKey secretKey;
//
//    @PostConstruct
//    protected void init() {
//        // 비밀키를 HMAC SHA 알고리즘에 맞는 Key 객체로 변환
//        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
//    }
//
//    // 토큰 검증 & 토큰의 정보 가져오는 메소드
//    public Claims parseAndValidateToken(String token) {
//        try {
//            String cleanToken = token.startsWith("Bearer ") ? token.substring(7) : token;
//
//            return Jwts.parser()
//                    .verifyWith(secretKey)
//                    .build()
//                    .parseSignedClaims(cleanToken)
//                    .getPayload();
//        } catch (Exception e) {
//            // SignatureException, ExpiredJwtException 등 발생 시
//            throw new IllegalArgumentException("유효하지 않은 토큰입니다.");
//        }
//    }
//
//    @Transactional
//    public AuthResult login(String loginId, String password) {
//        var authUser = authUserRepository.findByLoginId(loginId)
//                .orElseThrow(this::unauthorized);
//
//        if (authUser.getPasswordHash() == null || !passwordEncoder.matches(password, authUser.getPasswordHash())) {
//            throw unauthorized();
//        }
//
//        Long userId = authUser.getUserId();
//
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
//        user.setLastLoginAt(LocalDateTime.now());
//
//        List<String> roles = userRolesRepository.findRoleCodesByUserId(userId);
//        String access = jwtTokenProvider.createAccessToken(userId, roles, user.getNickname());
//
//
//        String refreshOpaque = tokenService.createRefreshOpaque();
//        String refreshHash = tokenService.hashRefresh(refreshOpaque);
//
//        LocalDateTime now = LocalDateTime.now();
//        LocalDateTime expiresAt = tokenService.computeRefreshExpiresAt(now);
//
//
//        AuthSession session = new AuthSession();
//        session.setUserId(userId);
//        session.setRefreshHash(refreshHash);
//        session.setExpiresAt(expiresAt);
//        session.setCreatedAt(now);
//
//        authSessionRepository.save(session);
//
//        return new AuthResult(access, refreshOpaque);
//    }
//
//    @Transactional
//    public AuthResult refresh(String refreshOpaque) {
//        if (refreshOpaque == null || refreshOpaque.isBlank()) throw unauthorized();
//
//        String presentedHash = tokenService.hashRefresh(refreshOpaque);
//
//        var session = authSessionRepository.findByRefreshHash(presentedHash)
//                .orElseThrow(this::unauthorized);
//
//        LocalDateTime now = LocalDateTime.now();
//
//        User user = userRepository.findById(session.getUserId()).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
//
//
//        // 만료
//        if (session.getExpiresAt() != null && session.getExpiresAt().isBefore(now)) {
//            throw unauthorized();
//        }
//
//        // 재사용 탐지(이미 revoked 된 refresh가 들어옴)
//        if (session.getRevokedAt() != null) {
//            authSessionRepository.revokeAllActiveByUserId(session.getUserId(), now);
//            throw unauthorized();
//        }
//
//        // 정상 → rotation
//        String newOpaque = tokenService.createRefreshOpaque();
//        String newHash = tokenService.hashRefresh(newOpaque);
//        LocalDateTime newExpiresAt = tokenService.computeRefreshExpiresAt(now);
//
//        session.setRevokedAt(now);
//        session.setReplacedByHash(newHash);
//        session.setLastUsedAt(now);
//        authSessionRepository.save(session);
//
//        AuthSession newSession = new AuthSession();
//        newSession.setUserId(session.getUserId());
//        newSession.setRefreshHash(newHash);
//        newSession.setExpiresAt(newExpiresAt);
//        newSession.setCreatedAt(now);
//        authSessionRepository.save(newSession);
//
//        List<String> roles = userRolesRepository.findRoleCodesByUserId(session.getUserId());
//
//        System.out.println("DEBUG: roles = " + roles);
//
//        System.out.println("DEBUG: nickname = " + user.getNickname());
//        String access = jwtTokenProvider.createAccessToken(session.getUserId(), roles, user.getNickname());
//        System.out.println("DEBUG: access = " + access);
//        return new AuthResult(access, newOpaque);
//    }
//
//    @Transactional
//    public void logout(String refreshOpaque) {
//        if (refreshOpaque == null || refreshOpaque.isBlank()) return;
//
//        String hash = tokenService.hashRefresh(refreshOpaque);
//
//        authSessionRepository.findByRefreshHash(hash).ifPresent(s -> {
//            if (s.getRevokedAt() == null) {
//                s.setRevokedAt(LocalDateTime.now());
//                authSessionRepository.save(s);
//            }
//        });
//    }
//
//    @Transactional
//    public String signUp(SignUpReq req) {
//
//        if (authUserRepository.existsByLoginId(req.loginId())) {
//            throw new BusinessException(ErrorCode.CONFLICT, "이미 존재하는 이메일입니다.");
//        }
//
//        if (userRepository.existsByNickname(req.nickname())) {
//            throw new BusinessException(ErrorCode.CONFLICT, "이미 존재하는 닉네임입니다.");
//        }
//
//
//        var now = LocalDateTime.now();
//        //약관 동의 처리
//        // 1. 요청된 약관 ID 중복 제거 및 추출
//        var consentDtos = req.consentDtos();
//
//        Map<Long, Boolean> uniqueConsentMap =
//                consentDtos.stream().collect(
//                        Collectors.toMap(
//                                SignUpReq.PolicyConsentDto::policyId,
//                                SignUpReq.PolicyConsentDto::agreed,
//                                (a, b) -> b // 중복이면 마지막 값 사용
//                        ));
//
//        var policyIds = uniqueConsentMap.keySet().stream().toList();
//        // 2. DB에서 약관 조회
//        var policies = policyRepository.findAllById(policyIds);
//
//        //존재 하지 않는 약관
//        if (policies.size() != policyIds.size()) {
//            throw new BusinessException(ErrorCode.BAD_REQUEST, "존재하지 않는 약관이 포함되어 있습니다.");
//        }
//
//        Map<Long, Policy> policyMap = policies.stream()
//                .collect(Collectors.toMap(Policy::getId, p -> p));
//        // 약관 유효성 및 필수 동의여부
//        List<Policy> activePolicies = policyRepository.findActiveLatestByLocale("ko-KR", now);
//
//        var requiredPolicyIds = activePolicies.stream()
//                .filter(p -> Boolean.TRUE.equals(p.getRequired()))
//                .map(Policy::getId)
//                .toList();
//
//
//        for (var requiredId : requiredPolicyIds) {
//            Policy p = policyMap.get(requiredId);
//
//            // A. 발행 상태 및 기간 확인
//            if (!"PUBLISHED".equals(p.getStatus())) {
//                throw new BusinessException(ErrorCode.BAD_REQUEST, "발행되지 않은 약관입니다: " + p.getType());
//            }
//            if (p.getEffectiveAt() == null || p.getEffectiveAt().isAfter(now)) {
//                throw new BusinessException(ErrorCode.BAD_REQUEST, "아직 시행되지 않은 약관입니다: " + p.getType());
//            }
//
//            // B. 유저가 '동의(true)' 했는지 확인하여 필수 약관 체크리스트에 추가
//            if (!Boolean.TRUE.equals(uniqueConsentMap.get(requiredId))) {
//                throw new BusinessException(ErrorCode.BAD_REQUEST, "필수 약관에 모두 동의해야 합니다.");
//            }
//        }
//
//        //유저 정보
//        User user = UserInsertReq.
//                fromUser(req.loginId(), req.address(), req.addressDetail(), req.nickname(), passwordEncoder.encode(req.password()), req.birth());
//
//        User savedUser = userRepository.save(user);
//
//
//        var consentEntities = activePolicies.stream()
//                .map(p -> {
//                            boolean agreed = Boolean.TRUE.equals(uniqueConsentMap.get(p.getId()));
//
//                            return UserConsent.builder()
//                                    .user(savedUser)
//                                    .policy(p)
//                                    .consentType(p.getType())
//                                    .status(agreed)
//                                    .given_at(agreed ? now : null)
//                                    .revoked_at(null)
//                                    .build();
//                        }
//                ).toList();
//
//        userconsentRepository.saveAll(consentEntities);
//
//
//        //유저 로그인 정보
//        AuthUser authUser = AuthUser.builder()
//                .user(savedUser)
//                .loginId(req.loginId())
//                .passwordHash(passwordEncoder.encode(req.password()))
//                .passwordChangedAt(now)
//                .build();
//        authUserRepository.save(authUser);
//        return req.nickname();
//    }
//
//    public void PasswordChange(AuthController.ChangeReq req, Long id) {
//        AuthUser user = authUserRepository.findByUserId(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
//
//        if (!req.changePw().equals(req.repeat())) {
//            throw new BusinessException(ErrorCode.VALIDATION_ERROR);
//        }
//
//        user.setPasswordHash(passwordEncoder.encode(req.changePw()));
//
//    }
//
//    public void ConfirmId(AuthController.ConfirmId id) {
//
//    }
//
//    public boolean checkDup(String type, String value) {
//        boolean exist = true;
//        if ("loginId".equals(type)) {
//            exist = authUserRepository.existsByLoginId(value);
//            return exist;
//        } else if ("nickname".equals(type)) {
//            exist = userRepository.existsByNickname(value);
//            return exist;
//        }
//        return exist;
//    }
//
//    // 사용자 임시 비밀번호 생성 전 본인인증(6자리)
/// /    @Transactional
/// /    public void sendVerificationCode(String email) {
/// /        // 1. 유저 존재 확인
/// /        authUserRepository.findByLoginId(email)
/// /                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND,"해당 이메일의 사용자를 찾을 수 없습니다."));
/// /
/// /        // 2. 6자리 난수 생성(인증 코드)
/// /        String code = String.valueOf((int)(Math.random() * 899999) + 100000);
/// /
/// /        // 3. DB 업데이트(이메일, 인증코드 저장)
/// /        verificationRepository.save(new EmailVerification(email,code));
/// /
/// /        // 4. 메일 전송(평문 PW 전송)
/// /        SimpleMailMessage message = new SimpleMailMessage();
/// /        message.setTo(email);
/// /        message.setSubject("[WordMark] 본인확인 인증번호");
/// /        message.setText("안녕하세요. 요청하신 인증번호는 [" + code + "] 입니다.\n5분 이내에 입력해 주세요.");
/// /        mailSender.send(message);
/// /
/// /    }
/// /
/// /    @Transactional
/// /    public void verifyAndSendTempPw(String email, String code){
/// /        // 1. 최근 발급된 코드 조회
/// /        EmailVerification verification = verificationRepository.findTopByEmailAndCodeOrderByExpiredAtDesc(email, code)
/// /                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST,"인증번호가 일치하지 않습니다."));
/// /
/// /        // 2. 만료 여부 확인
/// /        if (verification.isExpired()) throw new RuntimeException("만료된 인증입니다.");
/// /
/// /        // 3. 인증성공 처리
/// /        verification.verify();
/// /
/// /        // 4. 실제 임시 비밀번호 발송로직 호출
/// /        sendTemporaryPassword(email);
/// /    }
/// /
/// /    @Transactional
/// /    public void sendTemporaryPassword(String email) {
/// /        // 1. 유저 존재 확인
/// /        AuthUser user = authUserRepository.findByLoginId(email)
/// /                .orElseThrow(() -> new RuntimeException("해당 이메일의 사용자를 찾을 수 없습니다."));
/// /
/// /        // 2. 임시 비밀번호 생성 (8자리 무작위 문자열)
/// /        String tempPassword = UUID.randomUUID().toString().substring(0, 8);
/// /
/// /        // 3. DB 업데이트 (암호화하여 저장)
/// /        user.updatePassword(passwordEncoder.encode(tempPassword));
/// /
/// /        // 4. 메일 전송 (평문 비밀번호 발송)
/// /        sendEmail(email, tempPassword);
/// /    }
/// /
/// /    private void sendEmail(String to, String tempPassword) {
/// /        SimpleMailMessage message = new SimpleMailMessage();
/// /        message.setTo(to);
/// /        message.setSubject("[WordMark] 임시 비밀번호 발급 안내");
/// /        message.setText("안녕하세요. 요청하신 임시 비밀번호는 [" + tempPassword + "] 입니다.\n로그인 후 반드시 비밀번호를 변경해 주세요.");
/// /        mailSender.send(message);
/// /    }
//
//    private ResponseStatusException unauthorized() {
//        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
//    }
//
//    // TODO :  accessToken 생성 + refreshOpaque 발급 + refresh쿠키 생성
//    public IssueResult issueTokens(Long userId) {
//        return null;
//    }
//
//    public record AuthResult(String accessToken, String refreshOpaque) {
//    }
//
//    public record IssueResult(String accessToken, ResponseCookie refreshCookie) {
//    }
//}