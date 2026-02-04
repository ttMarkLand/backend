package com.example.demo.domain.user.Mapper;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.domain.user.DTO.OauthUserInfoReq;

import java.util.Map;

public interface OAuth2UserInfoMapper {
    OAuthProvider provider();

    OauthUserInfoReq map (Map<String, Object> attributes,Map<String, Object> idTokenClaims);

}
