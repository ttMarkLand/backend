package com.example.demo.base.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 모든 경로(/api/** 뿐만 아니라 전체)에 대해 CORS 설정을 적용합니다.
        registry.addMapping("/**")
                // 프론트엔드 서버 주소를 허용합니다.
                .allowedOrigins("http://localhost:3000")
                // 모든 HTTP 메서드(GET, POST, PUT, DELETE 등)를 허용합니다.
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                // 모든 헤더를 허용합니다.
                .allowedHeaders("*")
                // 쿠키나 인증 정보를 포함한 요청을 허용합니다.
                .allowCredentials(true)
                // 브라우저에서 설정을 캐싱할 시간을 지정합니다.
                .maxAge(3600);
    }
}
