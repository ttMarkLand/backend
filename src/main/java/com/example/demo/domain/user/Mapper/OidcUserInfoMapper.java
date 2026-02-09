package com.example.demo.domain.user.Mapper;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.user.dto.Oauth2UserInfoReq;
import com.example.demo.domain.user.utils.Attrs;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OidcUserInfoMapper {

    public Oauth2UserInfoReq map(
            OAuthProvider provider,
            Map<String, Object> attributes,
            Map<String, Object> idTokenClaims
    ) {
        // OIDC 우선: id_token claims가 있으면 그걸 “표준 입력”으로 사용
        Map<String, Object> src = (idTokenClaims != null) ? idTokenClaims : attributes;

        return switch (provider) {
            case GOOGLE -> mapGoogle(src);
            case LINE -> mapLine(src);
            case KAKAO -> mapKakao(src, attributes, idTokenClaims);
        };
    }

    private Oauth2UserInfoReq mapGoogle(Map<String, Object> src) {
        String sub = Attrs.asString(src.get("sub"));
        if (sub == null) throw new IllegalStateException("google sub is missing");

        String email = Attrs.asString(src.get("email"));
        Boolean verified = asBoolean(src.get("email_verified"));
        String name = Attrs.asString(src.get("name"));

        return new Oauth2UserInfoReq(OAuthProvider.GOOGLE, sub, email, verified, name);
    }

    private Oauth2UserInfoReq mapLine(Map<String, Object> src) {
        String sub = Attrs.asString(src.get("sub"));
        if (sub == null) throw new IllegalStateException("line sub is missing");

        String email = Attrs.asString(src.get("email")); // LINE은 없을 수도 있음
        String name = Attrs.asString(src.get("name"));

        return new Oauth2UserInfoReq(OAuthProvider.LINE, sub, email, false, name);
    }

    private Oauth2UserInfoReq mapKakao(
            Map<String, Object> src,
            Map<String, Object> attributes,
            Map<String, Object> idTokenClaims
    ) {
        // ✅ “OIDC 형식으로 바꾼다”면: Kakao도 가능하면 sub/email/name을 id_token에서 받는 게 정석
        // 다만 Kakao가 OIDC 미사용(= idTokenClaims null)인 환경도 흔해서 fallback 유지 추천

        if (idTokenClaims != null) {
            // ⚠️ 여기 claim 이름은 Kakao OIDC 설정/스코프에 따라 다를 수 있음 (불확실)
            String sub = Attrs.asString(src.get("sub"));
            if (sub == null) throw new BusinessException(ErrorCode.BAD_REQUEST, "kakao sub(id_token)이 없습니다.");

            String email = Attrs.asString(src.get("email"));
            String name = firstNonBlank(
                    Attrs.asString(src.get("name")),
                    Attrs.asString(src.get("nickname"))
            );

            return new Oauth2UserInfoReq(OAuthProvider.KAKAO, sub, email, false, name);
        }

        // fallback: 기존 attributes 기반 (현재 KakaoUserInfoMapper 로직)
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
