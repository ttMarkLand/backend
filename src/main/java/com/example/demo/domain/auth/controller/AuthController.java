package com.example.demo.domain.auth.controller;

import com.example.demo.base.config.CookieProperties;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.domain.auth.DTO.LoginRequest;
import com.example.demo.domain.auth.DTO.LoginResponse;
import com.example.demo.domain.auth.DTO.SignUpReq;
import com.example.demo.domain.auth.DTO.*;
import com.example.demo.domain.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CookieProperties cookieProps;


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req) {
        // 서비스에서 토큰과 쿠키 생성까지 모두 처리해서 반환받음
        AuthService.IssueResult result = authService.login(req.email(), req.password());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, result.refreshCookie().toString())
                .body(new LoginResponse(result.accessToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(HttpServletRequest request) {
        String refreshOpaque = readCookie(request, cookieProps.getRefreshName());

        // 서비스에서 검증, 로테이션, 새 쿠키 생성까지 완료된 결과 수신
        AuthService.IssueResult result = authService.refresh(refreshOpaque);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, result.refreshCookie().toString())
                .body(new LoginResponse(result.accessToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String refreshOpaque = readCookie(request, cookieProps.getRefreshName());

        // 2. 서비스 호출 (DB 처리 + 삭제용 쿠키 생성까지 위임)
        ResponseCookie cleared = authService.logout(refreshOpaque);

        // 3. 응답 헤더에 "삭제 명령 쿠키" 실어 보내기
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .build();
    }

    @PostMapping("/signup")
    public ResponseEntity<?> SignUp(@Valid @RequestBody SignUpReq req) {
        String nick = authService.signUp(req);
        return ResponseEntity.status(201).body(nick + " 님 회원가입이 완료되었습니다.");
    }

    @PostMapping("/confirm")
    public ResponseEntity<?> LoginIdConfirm(@RequestBody ConfirmId id) {
        authService.ConfirmId(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/pwcng/{id}")
    public ResponseEntity<?> passwordChange(@RequestBody ChangeReq req, @RequestParam Long id) {
        authService.PasswordChange(req, id);
        return ResponseEntity.ok().build();
    }


    // --- Private Helper Methods ---
    private String readCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;
        for (var c : request.getCookies()) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }

    @PostMapping("/check")
    public ResponseEntity<Boolean> checkDuplicate(
            @RequestParam String type,
            @RequestParam String value
    ) {
        System.out.println("type :" + type + "value: " + value);
        boolean exist = authService.checkDup(type, value);
        return ResponseEntity.ok(exist);
    }

//
//    // 본인인증 6자리 인증코드 발송(임시비번 발급 전 본인인증 단계)
//    public ResponseEntity<?> sendCode(@RequestBody EmailRequest req) {
//        authService.sendVerificationCode(req.email());
//        return ResponseEntity.ok("인증코드가 발송되었습니다.");
//    }
//
//    // 코드 검증 및 임시 비밀번호 발급
//    public ResponseEntity<?> verifyAndReset(@RequestBody VerifyAndResetReq req) {
//        authService.verifyAndSendTempPw(req.email(), req.code());
//        return ResponseEntity.ok("인증에 성공하셨습니다! 임시 비밀번호가 발송되었습니다.");
//    }

    public record ChangeReq(String changePw, String repeat) {
    }

    public record ConfirmId(String loginId) {
    }
}
