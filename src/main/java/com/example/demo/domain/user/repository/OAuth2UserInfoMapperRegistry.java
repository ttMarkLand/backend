package com.example.demo.domain.user.repository;

import com.example.demo.base.enums.OAuthProvider;
import com.example.demo.domain.user.Mapper.OAuth2UserInfoMapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OAuth2UserInfoMapperRegistry {

    private final Map< OAuthProvider, OAuth2UserInfoMapper> map = new HashMap<>();

    public OAuth2UserInfoMapperRegistry(List<OAuth2UserInfoMapper> mappers) {
        for (var m : mappers) map.put(m.provider(), m);
    }

    public OAuth2UserInfoMapper get(String provider) {
        var mapper = map.get(provider);
        if (mapper == null) throw new IllegalArgumentException("Unsupported provider: " + provider);
        return mapper;
    }
}
