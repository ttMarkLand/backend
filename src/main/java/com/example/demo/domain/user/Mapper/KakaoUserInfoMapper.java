package com.example.demo.domain.user.Mapper;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.base.exception.BusinessException;
import com.example.demo.base.exception.ErrorCode;
import com.example.demo.domain.user.DTO.Oauth2UserInfoReq;
import com.example.demo.domain.user.utils.Attrs;

import java.util.Map;

public class KakaoUserInfoMapper implements OAuth2UserInfoMapper{

    @Override
    public OAuthProvider provider(){
        return OAuthProvider.KAKAO;
    }

    @Override
    public Oauth2UserInfoReq map(Map<String, Object> attributes, Map<String, Object> idTokenClaims) {
        String id =  Attrs.asString(attributes.get("id"));
        if (id == null) throw new BusinessException(ErrorCode.BAD_REQUEST,"kakao id가 없습니다.");

        Map<String, Object> account = Attrs.asMap(attributes.get("kakao_account"));
        Map<String, Object> profile = account == null ? null : Attrs.asMap(account.get("profile"));
        Map<String, Object> props =  Attrs.asMap(attributes.get("properties"));

        String email = account == null ? null : Attrs.asString(account.get("email"));

        String name = firstNonNull(
                profile == null ? null : Attrs.asString(profile.get("nickname")),
                props == null ? null :  Attrs.asString(props.get("nickname"))
        );

        String imageUrl = firstNonNull(
                profile == null ? null :  Attrs.asString(profile.get("profile_image_url")),
                profile == null ? null :  Attrs.asString(profile.get("thumbnail_image_url")),
                props == null ? null :  Attrs.asString(props.get("profile_image"))
        );
        return new Oauth2UserInfoReq("kakao", id, email, false, name, imageUrl);
    }

    private String firstNonNull(String... xs) {
        for (var x : xs) if (x != null && !x.isBlank()) return x;
        return null;
    }
}
