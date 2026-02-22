package com.example.demo.domain.auth.Handler;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.domain.auth.JWT.JWTTokenProvider;
import com.example.demo.domain.auth.service.AuthService;
import com.example.demo.domain.auth.service.PendingSocialAuthService;
import com.example.demo.domain.user.Mapper.OAuth2UserInfoMapper;
import com.example.demo.domain.user.dto.Oauth2UserInfoReq;
import com.example.demo.domain.user.entity.User;
import com.example.demo.domain.user.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final PendingSocialAuthService pendingSocialAuthService;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final OAuth2UserInfoMapper oAuth2UserInfoMapper;

    @Value("${app.front.social-complete-url}")
    private String frontCompleteUrl;

    @Value("${app.front.social-login-url}")
    private String frontUrl;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        OAuth2AuthenticationToken auth = (OAuth2AuthenticationToken) authentication;
        String registrationId = auth.getAuthorizedClientRegistrationId();

        OAuthProvider provider = OAuthProvider.fromRegistrationId(registrationId);

        OAuth2User principal = auth.getPrincipal();
        Map<String, Object> attributes = principal.getAttributes();

        Map<String, Object> idTokenClaims = null;
        if (principal instanceof OidcUser oidcUser) {
            idTokenClaims = oidcUser.getIdToken().getClaims();
        }

        Oauth2UserInfoReq info = oAuth2UserInfoMapper.map(provider, attributes, idTokenClaims);
        Optional<User> existingUser = userRepository.findByProviderAndProviderUserId(provider, info.providerUserId());
        if (existingUser.isPresent()) {
            // ==========================================
            // 🚪 CASE 1: 이미 가입된 유저 -> 로그인 처리
            // ==========================================
            User user = existingUser.get();

            // A. 액세스/리프레시 토큰 발급
            AuthService.IssueResult tokens = authService.issueToken(user.getId(),false);

            // B. 리프레시 토큰은 HttpOnly 쿠키로 설정 (보안)
            response.addHeader(HttpHeaders.SET_COOKIE, tokens.refreshCookie().toString());

            // C. 메인 페이지로 리다이렉트 (액세스 토큰 전달)
            String redirectUrl = UriComponentsBuilder.fromUriString(frontUrl) // 메인 홈으로
                    .queryParam("accessToken", tokens.accessToken())
                    .build()
                    .toUriString();

            response.sendRedirect(redirectUrl);
        } else {
            // ==========================================
            // 📝 CASE 2: 신규 유저 -> 회원가입(추가정보) 페이지로 이동
            // ==========================================

            // 기존 로직 유지
            String rawToken = pendingSocialAuthService.createPending(info);

            String redirectUrl = UriComponentsBuilder
                    .fromHttpUrl(frontCompleteUrl)
                    .queryParam("token", rawToken)
                    .build()
                    .toUriString();

            response.sendRedirect(redirectUrl);
        }

    }

}
