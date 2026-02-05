package com.example.demo.domain.auth.Handler;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.domain.auth.service.PendingSocialAuthService;
import com.example.demo.domain.user.DTO.Oauth2UserInfoReq;
import com.example.demo.domain.user.repository.OAuth2UserInfoMapperRegistry;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final OAuth2UserInfoMapperRegistry oAuth2UserInfoMapperRegistry;
    private final PendingSocialAuthService pendingSocialAuthService;

    @Value("${app.front.social-complete-url}")
    private String frontCompleteUrl;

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
        Map<String,Object> attributes = principal.getAttributes();

        Map<String, Object> idTokenClaims = null;
        if (principal instanceof OidcUser oidcUser) {
            idTokenClaims = oidcUser.getIdToken().getClaims();
        }

        Oauth2UserInfoReq info = oAuth2UserInfoMapperRegistry.get(provider.name()).map(attributes, idTokenClaims);

        String rawToken = pendingSocialAuthService.createPending(info);

        String redirect = UriComponentsBuilder
                .fromHttpUrl(frontCompleteUrl)
                .queryParam("token", rawToken)
                .build()
                .toUriString();

        response.sendRedirect(redirect);


    }

}
