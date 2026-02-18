package com.example.demo.base.config;


import com.example.demo.domain.auth.JWT.JWTAuthenticationFilter;
import com.example.demo.domain.auth.Handler.OAuth2LoginSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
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
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(auth -> auth
                        // CORS preflight 안전 처리
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ✅ 공개 엔드포인트
                        .requestMatchers("/oauth2/**", "/login/**").permitAll()

                        // SockJS/WebSocket handshake + SockJS transports
                        .requestMatchers("/ws-chat/**").permitAll()

                        .requestMatchers(
                                "/auth/login",
                                "/auth/refresh",
                                "/chatTalk/**", // [추가] 챗봇 API는 인증 없이 접근 가능하게 설정
                                "/api/attachment/**",
                                "/api/**"
                        ).permitAll()

                        // 최고관리자: 상담사 휴무 승인/조회
                        .requestMatchers(HttpMethod.GET, "/api/counselor/admin/**")
                        .hasAuthority("ROLE_ADMIN_MASTER")

                        .requestMatchers(HttpMethod.POST, "/api/counselor/reviewAbsence")
                        .hasAuthority("ROLE_ADMIN_MASTER")

                        // ✅ 전문가 신청: ROLE_USER만
                        .requestMatchers(HttpMethod.POST, "/api/expert/application")
                        .hasAuthority("ROLE_USER")

                        // ✅ 관리자(심사): ROLE_ADMIN_HR 또는 ROLE_MASTER_ADMIN
                        .requestMatchers("/api/admin/expert/apps/**")
                        .hasAnyAuthority("ROLE_ADMIN_HR", "ROLE_ADMIN_MASTER")

                        .requestMatchers("/api/admin/users/**")
                        .hasAnyAuthority("ROLE_ADMIN_HR", "ROLE_ADMIN_MASTER")

                        // ✅ 그 외는 로그인 필요
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth -> oauth
                        .successHandler(oAuth2LoginSuccessHandler)
                )
                // 2. JWT 필터 순서 유지
                .addFilterBefore(jwtfilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }


}
