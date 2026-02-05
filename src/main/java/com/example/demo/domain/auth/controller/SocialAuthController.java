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


    // TODO : 소셜 로그인 마무리
//    @PostMapping("/complete")
//    public ResponseEntity<SocialLoginResponse> complete(
//            @RequestBody SocialCompleteReq req,
//            HttpServletResponse response) {
//
//        }
//        var result = authService.issueTokens(userId); // 아래에 형태 예시 적어둠
//        ResponseCookie refreshCookie = result.refreshCookie();
//
//        pendingService.markUsed(p);
//
//        return ResponseEntity.ok().build();
//                .header("Set-Cookie", refreshCookie.toString())
//                .body(new SocialLoginResponse(result.accessToken()));
//    }


}
