package com.example.demo.domain.auth.JWT;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@AllArgsConstructor
// OncePerRequestFilter : Spring 제공 Filter  -요청당 1회 보장, 예외 처리 편함
public class JWTAuthenticationFilter extends OncePerRequestFilter {
    private final JWTTokenProvider jwtTokenProvider;

    @Override
    public void doFilterInternal(HttpServletRequest request,
                         HttpServletResponse response,
                         FilterChain chain)
    throws IOException, ServletException {
        String token = resolveBearerToken(request);

        if(token != null && jwtTokenProvider.validate(token)){
            Long userId = jwtTokenProvider.getUserId(token);
            List<String> roles = jwtTokenProvider.getRoles(token);

            var authorities =roles.stream()
                    .map(r->new SimpleGrantedAuthority("ROLE_"+r))
                    .toList();
            var auth = new UsernamePasswordAuthenticationToken(userId,null,authorities);
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(request, response);
    }
    private String resolveBearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if(header == null )return null;

        String prefix = "Bearer ";
        if (!header.startsWith(prefix))return null;

        String token = header.substring(prefix.length()).trim();
        return token.isEmpty() ? null : token;


    }


}
