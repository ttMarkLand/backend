package com.example.demo.domain.auth.controller;

import com.example.demo.base.config.CookieProperties;
import com.example.demo.domain.auth.DTO.LoginRequest;
import com.example.demo.domain.auth.DTO.LoginResponse;
import com.example.demo.domain.auth.DTO.SignUpReq;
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

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CookieProperties cookieProps;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req) {
        var result = authService.login(req.loginId(), req.password());

        ResponseCookie refreshCookie = buildRefreshCookie(result.refreshOpaque());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(new LoginResponse(result.accessToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(HttpServletRequest request) {
        // ↑ @CookieValue에 프로퍼티 직접 주입이 애매하면 아래처럼 이름 상수로 받는 방식으로 바꾸는 걸 추천
        // 또는 @CookieValue(name="refresh")로 고정하고 cookieProps.refreshName과 동일하게 맞추기
        String refreshOpaque = readCookie(request, cookieProps.getRefreshName());
        var result = authService.refresh(refreshOpaque);

        ResponseCookie refreshCookie = buildRefreshCookie(result.refreshOpaque());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(new LoginResponse(result.accessToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        String refreshOpaque = readCookie(request, cookieProps.getRefreshName());
        authService.logout(refreshOpaque);
        ResponseCookie cleared = clearRefreshCookie();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .build();
    }

    @PostMapping("signup")
    public ResponseEntity<?> SignUp(@Valid @RequestBody SignUpReq req)
    {
        String nick = authService.signUp(req);

        return ResponseEntity.status(201).body(nick + " 님 회원가입이 완료되었습니다.");
    }

    @PostMapping("/confirm")
    public ResponseEntity<?> LoginIdConfirm(@RequestBody ConfirmId id){
        authService.ConfirmId(id);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/pwcng/{id}")
    public ResponseEntity<?> passwordChange(@RequestBody ChangeReq req,@RequestParam Long id){
        authService.PasswordChange(req,id);

        return ResponseEntity.ok().build();
    }


    private ResponseCookie buildRefreshCookie(String value) {
        var b = ResponseCookie.from(cookieProps.getRefreshName(), value)
                .httpOnly(cookieProps.isHttpOnly())
                .secure(cookieProps.isSecure())
                .path(cookieProps.getPath() == null ? "/" : cookieProps.getPath())
                .sameSite(cookieProps.getSameSite() == null ? "Lax" : cookieProps.getSameSite())
                .maxAge(Duration.ofDays(cookieProps.getRefreshTtlDays()));

        if (cookieProps.getDomain() != null && !cookieProps.getDomain().isBlank()) {
            b.domain(cookieProps.getDomain());
        }
        return b.build();
    }

    private ResponseCookie clearRefreshCookie() {
        var b = ResponseCookie.from(cookieProps.getRefreshName(), "")
                .httpOnly(true)
                .secure(cookieProps.isSecure())
                .path(cookieProps.getPath() == null ? "/" : cookieProps.getPath())
                .sameSite(cookieProps.getSameSite() == null ? "Lax" : cookieProps.getSameSite())
                .maxAge(0);

        if (cookieProps.getDomain() != null && !cookieProps.getDomain().isBlank()) {
            b.domain(cookieProps.getDomain());
        }
        return b.build();
    }

    private String readCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;
        for (var c : request.getCookies()) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody @Valid ResetPasswordReq req) {
        // 1. 서비스 호출 (유저 확인 -> 임시 비번 생성 -> DB 업데이트 -> 메일 발송)
        authService.sendTemporaryPassword(req.email());

        return ResponseEntity.ok().body("임시 비밀번호가 메일로 발송되었습니다.");
    }

    public record ResetPasswordReq(
            @NotBlank @Email String email
    ) {}

    public record ChangeReq(String changePw,String repeat){}

    public record ConfirmId(String loginId){}
}
