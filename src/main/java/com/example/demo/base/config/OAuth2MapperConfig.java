//package com.example.demo.base.config;
//
//import com.example.demo.domain.user.Mapper.GoogleUserInfoMapper;
//import com.example.demo.domain.user.Mapper.KakaoUserInfoMapper;
//import com.example.demo.domain.user.Mapper.LineUserInfoMapper;
//import com.example.demo.domain.user.Mapper.OAuth2UserInfoMapper;
//import com.example.demo.domain.user.repository.OAuth2UserInfoMapperRegistry;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.util.List;
//
//@Configuration
//public class OAuth2MapperConfig {
//    @Bean
//    public OAuth2UserInfoMapper googleUserInfoMapper() {
//        return new GoogleUserInfoMapper();
//    }
//
//    @Bean
//    public OAuth2UserInfoMapper kakaoUserInfoMapper() {
//        return new KakaoUserInfoMapper();
//    }
//
//    @Bean
//    public OAuth2UserInfoMapper lineUserInfoMapper() {
//        return new LineUserInfoMapper();
//    }
//
//    @Bean
//    public OAuth2UserInfoMapperRegistry oAuth2UserInfoMapperRegistry(List<OAuth2UserInfoMapper> mappers) {
//        return new OAuth2UserInfoMapperRegistry(mappers);
//    }
//}
