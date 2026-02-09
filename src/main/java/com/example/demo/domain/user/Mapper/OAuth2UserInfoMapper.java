package com.example.demo.domain.user.Mapper;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.user.dto.Oauth2UserInfoReq;
import com.example.demo.domain.user.utils.Attrs;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OAuth2UserInfoMapper {

    public Oauth2UserInfoReq map(OAuthProvider provider,
                                 Map<String, Object> attributes,
                                 Map<String, Object> ignoredIdTokenClaims) {
        return switch (provider) {
            case KAKAO -> mapKakao(attributes);
            case LINE -> mapLineOAuth2(attributes);
            case GOOGLE -> mapGoogleOAuth2(attributes);
        };
    }

    private Oauth2UserInfoReq mapGoogleOAuth2(Map<String, Object> attributes) {
        // Google userinfo는 보통 sub/email/name을 준다(환경에 따라 키가 조금 다를 수 있음)
        String sub = Attrs.asString(attributes.get("sub"));
        if (sub == null) throw new BusinessException(ErrorCode.BAD_REQUEST, "google sub이 없습니다.");

        String email = Attrs.asString(attributes.get("email"));
        String name = Attrs.asString(attributes.get("name"));
        Boolean verified = asBoolean(attributes.get("email_verified"));

        return new Oauth2UserInfoReq(OAuthProvider.GOOGLE, sub, email, verified, name);
    }

    private Oauth2UserInfoReq mapLineOAuth2(Map<String, Object> attributes) {
        String userId = Attrs.asString(attributes.get("userId"));
        if (userId == null) throw new BusinessException(ErrorCode.BAD_REQUEST, "line userId가 없습니다.");

        String name = Attrs.asString(attributes.get("displayName"));
        return new Oauth2UserInfoReq(OAuthProvider.LINE, userId, null, false, name);
    }

    private Oauth2UserInfoReq mapKakao(Map<String, Object> attributes) {
        String id = Attrs.asString(attributes.get("id"));
        if (id == null) throw new BusinessException(ErrorCode.BAD_REQUEST, "kakao id가 없습니다.");

        Map<String, Object> account = Attrs.asMap(attributes.get("kakao_account"));
        Map<String, Object> profile = account == null ? null : Attrs.asMap(account.get("profile"));
        Map<String, Object> props = Attrs.asMap(attributes.get("properties"));

        String email = account == null ? null : Attrs.asString(account.get("email"));
        String name = firstNonBlank(
                profile == null ? null : Attrs.asString(profile.get("nickname")),
                props == null ? null : Attrs.asString(props.get("nickname"))
        );

        return new Oauth2UserInfoReq(OAuthProvider.KAKAO, id, email, false, name);
    }

    private Boolean asBoolean(Object v) {
        if (v == null) return null;
        if (v instanceof Boolean b) return b;
        return Boolean.parseBoolean(v.toString());
    }

    private String firstNonBlank(String... xs) {
        for (var x : xs) if (x != null && !x.isBlank()) return x;
        return null;
    }
}
