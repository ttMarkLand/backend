package com.example.demo.domain.auth.controller;


import com.example.demo.domain.auth.DTO.LoginResponse;
import com.example.demo.domain.auth.DTO.SocialCompleteReq;
import com.example.demo.domain.auth.DTO.SocialLoginResponse;
import com.example.demo.domain.auth.DTO.SocialPendingRes;
import com.example.demo.domain.auth.entity.PendingSocialAuth;
import com.example.demo.domain.auth.repository.AuthUserRepository;
import com.example.demo.domain.auth.service.AuthService;
import com.example.demo.domain.auth.service.PendingSocialAuthService;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.entity.UserOauthAccounts;
import com.example.demo.domain.user.repository.UserOauthAccountsRepository;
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
    private final AuthUserRepository authUserRepository;
    private final UserOauthAccountsRepository oauthRepo;
    private final UserRepository userRepository;
    private final AuthService authService;


    @GetMapping("/pending")
    public SocialPendingRes pending(@RequestParam("token") String token) {
        PendingSocialAuth p = pendingService.getValid(token);

        boolean emailExist = false;
        if (p.getProviderEmail() != null && !p.getProviderEmail().isBlank()) {
            emailExist = authUserRepository.existsByLoginId(p.getProviderEmail());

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
            @RequestBody SocialCompleteReq req,
            HttpServletResponse response) {
        PendingSocialAuth p = pendingService.getValid(req.token());

        var existing = oauthRepo.findByProviderAndProviderUserId(String.valueOf(p.getProvider()), p.getProviderUserId());
        Long userId;
        if (existing.isPresent()) {
            userId = existing.get().getUser().getId();
        } else {
//             User user = User.builder()
//                     .address(req.additionalInfo().address())
//                     .addressDetail(req.additionalInfo().addressDetail())
//                     .birth(req.additionalInfo().birth())
//                     .nickname(req.additionalInfo().nickname())
//                     .build();

//             user = userRepository.save(user);
//
//             UserOauthAccounts oa = new UserOauthAccounts();
//             oa.setUser(user);
//             oa.setProvider(p.getProvider());
//             oa.setProviderUserId(p.getProviderUserId());
//             oa.setProviderEmail(p.getProviderEmail());
//             oa.setProviderEmailVerified(false);
//
//             oauthRepo.save(oa);
//             userId = oa.getUser().getId();

        }
//        var result = authService.issueTokens(userId); // 아래에 형태 예시 적어둠
//        ResponseCookie refreshCookie = result.refreshCookie();
//
//        pendingService.markUsed(p);

        return ResponseEntity.ok().build();
//                .header("Set-Cookie", refreshCookie.toString())
//                .body(new SocialLoginResponse(result.accessToken()));
    }


}
