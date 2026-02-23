package com.example.demo.base.config;


import com.example.demo.domain.auth.JWT.JWTAuthenticationFilter;
import com.example.demo.domain.auth.Handler.OAuth2LoginSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 메서드 보안 안 써도 켜져있어도 무방(원하면 제거 가능)
public class SecurityConfig {

        private final JWTAuthenticationFilter jwtfilter;
        private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

        public SecurityConfig(JWTAuthenticationFilter jwtfilter, OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler) {
                this.jwtfilter = jwtfilter;
                this.oAuth2LoginSuccessHandler = oAuth2LoginSuccessHandler;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .addFilterBefore(jwtfilter, UsernamePasswordAuthenticationFilter.class)
                                .formLogin(form -> form.disable())
                                .httpBasic(basic -> basic.disable())

                                // ✅ /api/** 는 인증 실패 시 /login HTML 말고 401로
                                .exceptionHandling(ex -> ex
                                                .defaultAuthenticationEntryPointFor(
                                                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                                                new AntPathRequestMatcher("/api/**")))

                                .authorizeHttpRequests(auth -> auth
                                                // CORS preflight 안전 처리
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                                                // 공개 엔드포인트 (OAuth)
                                                .requestMatchers("/oauth2/**", "/login/**").permitAll()

                                                // WebSocket
                                                .requestMatchers("/ws-chat/**").permitAll()

                                                // Auth 공개 (백엔드 실제 매핑에 맞춤!)
                                                .requestMatchers(HttpMethod.POST,
                                                                "/api/auth/login",
                                                                "/api/auth/refresh",
                                                                "/api/auth/logout",
                                                                "/api/auth/signup",
                                                                "/api/auth/confirm",
                                                                "/api/auth/check",
                                                                "/api/auth/pwcng/**",
                                                                "/api/community/boards/**")
                                                .permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/boards/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/post-attachments/presign-view").permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/post-attachments/**/file", "GET")).permitAll()
                        .requestMatchers(new AntPathRequestMatcher("/api/boards/**/comments", "GET")).permitAll()

                        // 소셜 로그인 공개
                        .requestMatchers(new AntPathRequestMatcher("/api/auth/api/boards/**/comments/social/**")).permitAll()

                                                .requestMatchers("/chatTalk/admin/**")
                                                .hasAnyAuthority("ROLE_ADMIN_COUNSEL", "ROLE_ADMIN_MASTER")

                                                // 유저용 챗봇/기타 chatTalk 공개 유지
                                                .requestMatchers("/chatTalk/**").permitAll()
                                                .requestMatchers("/api/attachment/**").permitAll()

                                                // MASTER 전용 (가장 위에 둬야 함)
                                                .requestMatchers("/api/admin/master/**")
                                                .hasAuthority("ROLE_ADMIN_MASTER")

                                                // 최고관리자: 상담사 휴무 승인/조회
                                                .requestMatchers(HttpMethod.GET, "/api/counselor/admin/**")
                                                .hasAuthority("ROLE_ADMIN_MASTER")
                                                .requestMatchers(HttpMethod.POST, "/api/counselor/reviewAbsence")
                                                .hasAuthority("ROLE_ADMIN_MASTER")

                                                // 전문가 신청: ROLE_USER만
                                                .requestMatchers(HttpMethod.POST, "/api/expert/application")
                                                .hasAuthority("ROLE_USER")

                                                // 관리자(심사): ROLE_ADMIN_HR 또는 ROLE_ADMIN_MASTER
                                                .requestMatchers("/api/admin/expert/apps/**")
                                                .hasAnyAuthority("ROLE_ADMIN_HR", "ROLE_ADMIN_MASTER")
                                                .requestMatchers("/api/admin/users/**")
                                                .hasAnyAuthority("ROLE_ADMIN_HR", "ROLE_ADMIN_MASTER")

                                                .requestMatchers(HttpMethod.GET, "/api/policies/active").permitAll()
                                                // 번역 API: 레이트리밋으로 보호, 비로그인도 사용 가능 (UGC 번역 보기)
                                                .requestMatchers(HttpMethod.POST, "/api/translate").permitAll()
                                                // 서브커뮤니티 조회 (게시판 목록, 게시글 목록, 대시보드): 비회원 공개
                                                .requestMatchers(HttpMethod.GET, "/api/subcommunity/boards").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/subcommunity/boards/*/posts")
                                                .permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/subcommunity/boards/*/posts/*")
                                                .permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/subcommunity/posts").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/subcommunity/dashboard")
                                                .permitAll()

                                                // 그 외 API는 로그인 필요 (중요: /api/** 는 permitAll 금지)
                                                .requestMatchers("/api/**").authenticated()

                                                // 나머지도 로그인 필요
                                                .anyRequest().authenticated())
                                .oauth2Login(oauth -> oauth
                                                .successHandler(oAuth2LoginSuccessHandler));

                return http.build();
        }

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {
                CorsConfiguration config = new CorsConfiguration();
                config.setAllowedOrigins(List.of("http://localhost:3000"));
                config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
                config.setAllowedHeaders(List.of("*"));
                config.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                source.registerCorsConfiguration("/**", config);
                return source;
        }

}
