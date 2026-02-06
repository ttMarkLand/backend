package com.example.demo.domain.auth.controller;


import com.example.demo.domain.auth.DTO.SocialCompleteReq;
import com.example.demo.domain.auth.DTO.SocialLoginResponse;
import com.example.demo.domain.auth.DTO.SocialPendingRes;
import com.example.demo.domain.auth.entity.PendingSocialAuth;
import com.example.demo.domain.auth.service.AuthService;
import com.example.demo.domain.auth.service.PendingSocialAuthService;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/social")
@RequiredArgsConstructor
public class SocialAuthController {

    private final PendingSocialAuthService pendingService;
    private final UserRepository userRepository;
    private final AuthService authService;


    @GetMapping("/pending")
    public SocialPendingRes pending(@RequestParam("token") String token) {
        PendingSocialAuth p = pendingService.getValid(token);

        boolean emailExist = false;
        if (p.getProviderEmail() != null && !p.getProviderEmail().isBlank()) {
            emailExist = userRepository.existsByEmail(p.getProviderEmail());

        }
        return new SocialPendingRes(
                p.getProvider(),
                p.getProviderEmail(),
                p.getName(),
                emailExist
        );

    }


    @PostMapping("/complete")
    public ResponseEntity<SocialLoginResponse> complete(
            @RequestBody SocialCompleteReq req
    ) {
        // A. 임시 토큰으로 소셜 정보 조회 (검증)
        PendingSocialAuth pending = pendingService.getValid(req.token());

        // B. 서비스 로직 호출 (회원가입/로그인/통합 + 토큰 발급)
        AuthService.IssueResult result = authService.processSocialLogin(pending, req);

        // C. 사용한 임시 데이터 처리
        pendingService.markUsed(pending);

        // D. 응답 반환 (쿠키는 헤더에, 액세스 토큰은 바디에)
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, result.refreshCookie().toString())
                .body(new SocialLoginResponse(result.accessToken()));

    }


}
