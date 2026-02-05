package com.example.demo.base.config;


import com.example.demo.domain.auth.JWT.JWTAuthenticationFilter;
import com.example.demo.domain.auth.Handler.OAuth2LoginSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
@EnableMethodSecurity
public class SecurityConfig { // WebMvcConfigurer는 여기서 제거해도 됩니다.

    private final JWTAuthenticationFilter jwtfilter;
    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
    public SecurityConfig(JWTAuthenticationFilter jwtfilter, OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler){
        this.jwtfilter = jwtfilter;
        this.oAuth2LoginSuccessHandler=oAuth2LoginSuccessHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. CORS 설정 적용
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(auth -> auth
                                .requestMatchers("/oauth2/**", "/login/**").permitAll()
                        .requestMatchers(
                                "/auth/login",
                                "/auth/refresh",
                                "/chatTalk/**", // [추가] 챗봇 API는 인증 없이 접근 가능하게 설정
                                "/api/attachment/**",
                                "/api/**"
                        ).permitAll()
//                        .requestMatchers("").hasRole("ROLE_USER")
//                        .requestMatchers("").hasAnyRole(
//                                "ROLE_INSTRUCTOR",
//                                "ROLE_ADMIN_COUNSEL",
//                                "ROLE_ADMIN_FINANCE",
//                                "ROLE_ADMIN_CONTENT",
//                                "ROLE_ADMIN_HR",
//                                "ROLE_MASTER_ADMIN"
//                        )
                        //.requestMatchers("/api").hasRole("ROLE_ADMIN")
                        // .requestMatchers("/api/counselor/**").hasRole("ADMIN_COUNSEL")
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth -> oauth
                        .successHandler(oAuth2LoginSuccessHandler)
                )
                // 2. JWT 필터 순서 유지
                .addFilterBefore(jwtfilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 3. CORS 상세 설정 빈 추가 Nginx proxy 설정 시에 삭제
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of("http://localhost:3000")); // 프론트엔드 주소 허용
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);


        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

}
