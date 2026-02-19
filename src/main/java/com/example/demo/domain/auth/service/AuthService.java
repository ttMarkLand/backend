package com.example.demo.domain.auth.service;

import com.example.demo.base.enums.ROLE;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.auth.dto.SignUpReq;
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
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.demo.domain.user.entity.User;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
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

    // Token의 발급 중앙화
    @Transactional
    public IssueResult issueToken(Long userid) {
        User user = userRepository.findById(userid)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        List<String> roles = userRolesRepository.findRoleCodesByUserId(userid);
        String provider = user.getProvider() != null ? user.getProvider().name() : "LOCAL";
        String accessToken = jwtTokenProvider.createAccessToken(userid, roles, user.getNickname(), provider);

        String refreshOpaque = tokenService.createRefreshOpaque();
        String refreshHash = tokenService.hashRefresh(refreshOpaque);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = tokenService.computeRefreshExpiresAt(now);

        AuthSession authSession = AuthSession.builder()
                .userId(userid)
                .refreshHash(refreshHash)
                .expiresAt(expiresAt)
                .createdAt(now)
                .build();
        authSessionRepository.save(authSession);

        ResponseCookie refreshCookie = tokenService.createRefreshCookie(refreshOpaque);

        return new IssueResult(accessToken, refreshCookie);
    }

    // 토큰 검증 & 토큰의 정보 가져오는 메소드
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

    // userId로 CustomUserDetails를 만드는 전용 메소드
    public CustomUserDetails loadCustomUserDetails(Long userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        // 권한이 필요하면 여기서 부여 (최소 1개라도 넣는게 보통 좋음)
        List<GrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));

        return new CustomUserDetails(user, authorities);
    }

    @Transactional
    public IssueResult login(String loginId, String password) {
        var authUser = userRepository.findByEmail(loginId)
                .orElseThrow(this::unauthorized);

        if (authUser.getPassword() == null || !passwordEncoder.matches(password, authUser.getPassword())) {
            throw unauthorized();
        }

        User user = userRepository.findById(authUser.getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        user.setLastLoginAt(LocalDateTime.now());
        return issueToken(authUser.getId());
    }

    @Transactional
    public IssueResult refresh(String refreshOpaque) {
        if (refreshOpaque == null || refreshOpaque.isBlank())
            throw unauthorized();

        String presentedHash = tokenService.hashRefresh(refreshOpaque);
        var session = authSessionRepository.findByRefreshHash(presentedHash)
                .orElseThrow(this::unauthorized);
        LocalDateTime now = LocalDateTime.now();

        // 만료 체크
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

        session.setRevokedAt(now);
        session.setLastUsedAt(now);
        session.setReplacedByHash(newHash);
        authSessionRepository.save(session);
        // 7. 새 세션 저장 (issueTokens 메서드 로직 중 일부를 직접 구현해야 연결됨)
        // A. Access Token 발급
        User user = userRepository.findById(session.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        List<String> roles = userRolesRepository.findRoleCodesByUserId(user.getId());
        String provider = user.getProvider() != null ? user.getProvider().name() : "LOCAL";
        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), roles, user.getNickname(), provider);

        // B. 새 Refresh Token 세션 저장
        AuthSession newSession = new AuthSession();
        newSession.setUserId(session.getUserId());
        newSession.setRefreshHash(newHash);
        newSession.setExpiresAt(tokenService.computeRefreshExpiresAt(now));
        newSession.setCreatedAt(now);
        authSessionRepository.save(newSession);

        // C. 쿠키 생성
        ResponseCookie refreshCookie = tokenService.createRefreshCookie(newOpaque);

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
        // 삭제용 쿠키 반환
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
        // 유저 정보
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

        // 1) 같은 소셜 계정이 이미 있으면 로그인
        Optional<User> existingSocial = userRepository
                .findByProviderAndProviderUserId(pending.getProvider(), pending.getProviderUserId());

        if (existingSocial.isPresent()) {
            return issueToken(existingSocial.get().getId());
        }

        // 2) 신규 소셜 계정인데, 이메일이 이미 존재하면 "자동 병합 금지"
        // (이메일이 null일 수도 있으니 체크)
        if (pending.getProviderEmail() != null && !pending.getProviderEmail().isBlank()) {
            boolean emailExists = userRepository.existsByEmail(pending.getProviderEmail());
            if (emailExists) {
                // 여기서 provider 이동(덮어쓰기) 대신 "충돌"로 처리
                throw new BusinessException(ErrorCode.CONFLICT,
                        "이미 존재하는 이메일입니다. 기존 방식으로 로그인하거나 계정 연결을 진행하세요.");
            }
        }

        // 3) 완전 신규 가입
        User newUser = User.builder()
                .email(pending.getProviderEmail()) // LINE profile이면 null일 수 있음 -> 정책적으로 허용/불허 결정 필요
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

        return issueToken(savedUser.getId());
    }

    private void saveConsents(User user, List<SignUpReq.PolicyConsentDto> consentDtos) {
        if (consentDtos == null || consentDtos.isEmpty()) {
            // 약관 동의가 아예 없는 경우 (정책상 허용 안되면 여기서 에러 처리)
            // 필수 약관이 있다면 아래 검증 로직에서 걸러지므로 일단 진행
        }

        LocalDateTime now = LocalDateTime.now();

        // 1. 요청 데이터 Map 변환 (중복 제거)
        Map<Long, Boolean> uniqueConsentMap = consentDtos.stream()
                .collect(Collectors.toMap(
                        SignUpReq.PolicyConsentDto::policyId,
                        SignUpReq.PolicyConsentDto::agreed,
                        (oldVal, newVal) -> newVal // 중복 시 새 값 사용
                ));

        // 2. DB에서 요청된 약관 조회 및 존재 여부 확인
        var policyIds = uniqueConsentMap.keySet().stream().toList();
        if (!policyIds.isEmpty()) {
            var policies = policyRepository.findAllById(policyIds);
            if (policies.size() != policyIds.size()) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "존재하지 않는 약관 ID가 포함되어 있습니다.");
            }
        }

        // 3. 현재 유효한(Active) 약관 목록 조회 (필수 약관 체크용)
        // locale은 상황에 따라 user.getLocale() 등으로 변경 가능
        List<Policy> activePolicies = policyRepository.findActiveLatestByLocale("ko-KR", now);

        // 4. 필수 약관 동의 여부 검증
        // (Active한 약관 중 required가 true인 것들은 반드시 uniqueConsentMap에 true로 있어야 함)
        for (Policy p : activePolicies) {
            if (Boolean.TRUE.equals(p.getRequired())) {
                Boolean userAgreed = uniqueConsentMap.get(p.getId());
                if (!Boolean.TRUE.equals(userAgreed)) {
                    throw new BusinessException(ErrorCode.BAD_REQUEST, "필수 약관에 동의해야 합니다: " + p.getType());
                }
            }
        }

        // 5. UserConsent 엔티티 생성 및 저장
        // (요청온 것만 저장할지, Active한 모든 약관에 대해 저장할지 결정 필요.
        // 보통은 Active한 정책 기준으로 저장합니다.)
        List<UserConsent> consentEntities = activePolicies.stream()
                .map(p -> {
                    boolean agreed = Boolean.TRUE.equals(uniqueConsentMap.get(p.getId()));
                    return UserConsent.builder()
                            .user(user) // 넘겨받은 User 객체 사용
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

    // // 사용자 임시 비밀번호 생성 전 본인인증(6자리)
    // @Transactional
    // public void sendVerificationCode(String email) {
    // // 1. 유저 존재 확인
    // userRepository.findByEmail(email)
    // .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "해당 이메일의
    // 사용자를 찾을 수 없습니다."));
    //
    // // 2. 6자리 난수 생성(인증 코드)
    // String code = String.valueOf((int)(Math.random() * 899999) + 100000);
    //
    // // 3. DB 업데이트(이메일, 인증코드 저장)
    // verificationRepository.save(new EmailVerification(email,code));
    //
    // // 4. 메일 전송(평문 PW 전송)
    // SimpleMailMessage message = new SimpleMailMessage();
    // message.setTo(email);
    // message.setSubject("[WordMark] 본인확인 인증번호");
    // message.setText("안녕하세요. 요청하신 인증번호는 [" + code + "] 입니다.\n5분 이내에 입력해 주세요.");
    // mailSender.send(message);
    //
    // }
    //
    // @Transactional
    // public void verifyAndSendTempPw(String email, String code){
    // // 1. 최근 발급된 코드 조회
    // EmailVerification verification =
    // verificationRepository.findTopByEmailAndCodeOrderByExpiredAtDesc(email, code)
    // .orElseThrow(() -> new BusinessException(ErrorCode.BAD_REQUEST,"인증번호가 일치하지
    // 않습니다."));
    //
    // // 2. 만료 여부 확인
    // if (verification.isExpired()) throw new RuntimeException("만료된 인증입니다.");
    //
    // // 3. 인증성공 처리
    // verification.verify();
    //
    // // 4. 실제 임시 비밀번호 발송로직 호출
    // sendTemporaryPassword(email);
    // }
    //
    // @Transactional
    // public void sendTemporaryPassword(String email) {
    // // 1. 유저 존재 확인
    // User user = userRepository.findByLoginId(email)
    // .orElseThrow(() -> new RuntimeException("해당 이메일의 사용자를 찾을 수 없습니다."));
    //
    // // 2. 임시 비밀번호 생성 (8자리 무작위 문자열)
    // String tempPassword = UUID.randomUUID().toString().substring(0, 8);
    //
    // // 3. DB 업데이트 (암호화하여 저장)
    // user.updatePassword(passwordEncoder.encode(tempPassword));
    //
    // // 4. 메일 전송 (평문 비밀번호 발송)
    // sendEmail(email, tempPassword);
    // }
    //
    // private void sendEmail(String to, String tempPassword) {
    // SimpleMailMessage message = new SimpleMailMessage();
    // message.setTo(to);
    // message.setSubject("[WordMark] 임시 비밀번호 발급 안내");
    // message.setText("안녕하세요. 요청하신 임시 비밀번호는 [" + tempPassword + "] 입니다.\n로그인 후 반드시
    // 비밀번호를 변경해 주세요.");
    // mailSender.send(message);
    // }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }

    public record IssueResult(String accessToken, ResponseCookie refreshCookie) {
    }
}