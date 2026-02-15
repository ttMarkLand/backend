package com.example.demo.domain.auth.JWT;

import com.example.demo.base.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Component
public class JWTTokenProvider {
    private final JwtProperties props;
    private final SecretKey currentKey;
    private final SecretKey previousKey;

    public JWTTokenProvider(JwtProperties props) {
        this.props = props;
        this.currentKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(props.getSecretCurrentBase64()));

        String prev = props.getSecretPreviousBase64();
        this.previousKey = (prev == null || prev.isBlank())
                ? null
                : Keys.hmacShaKeyFor(Decoders.BASE64.decode(prev));
    }

    public String createAccessToken(Long userId, List<String> roles, String nickname, String provider) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(props.getAccessTokenTtlSeconds());

        return Jwts.builder()
                .issuer(props.getIssuer())
                .subject(String.valueOf(userId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .claim("roles", roles)
                .claim("nickname", nickname)
                .claim("provider", provider != null ? provider : "LOCAL") // provider claim 추가
                .signWith(currentKey) // 발급은 current만
                .compact();
    }

    public boolean validate(String token) {
        try {
            parseWithAnyKey(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Long getUserId(String token) {
        return Long.parseLong(parseWithAnyKey(token).getPayload().getSubject());
    }

    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        Object v = parseWithAnyKey(token).getPayload().get("roles");
        return v == null ? List.of() : (List<String>) v;
    }

    private Jws<Claims> parseWithAnyKey(String token) {
        // 1) current로 검증
        try {
            return Jwts.parser().verifyWith(currentKey).build().parseSignedClaims(token);
        } catch (JwtException e) {
            // 2) previous가 있을 때만 fallback
            if (previousKey == null)
                throw e;
            return Jwts.parser().verifyWith(previousKey).build().parseSignedClaims(token);
        }
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${app.jwt.secret-current-base64}") String secret) {
        var key = new SecretKeySpec(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).build();
    }

    public Claims parseAndValidate(String token) {
        return parseWithAnyKey(token).getPayload();
    }
}
