package com.example.demo.domain.user.Mapper;

import com.example.demo.domain.user.repository.OAuthUserInfoMapperRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OAuth2MapperConfig {
    @Bean
    public OAuth2UserInfoMapper googleUserInfoMapper() {
        return new GoogleUserInfoMapper();
    }

    @Bean
    public OAuth2UserInfoMapper kakaoUserInfoMapper() {
        return new KakaoUserInfoMapper();
    }

    @Bean
    public OAuth2UserInfoMapper lineUserInfoMapper() {
        return new LineUserInfoMapper();
    }

    @Bean
    public OAuthUserInfoMapperRegistry oAuth2UserInfoMapperRegistry(List<OAuth2UserInfoMapper> mappers) {
        return new OAuthUserInfoMapperRegistry(mappers);
    }
}
