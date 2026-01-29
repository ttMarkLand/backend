package com.example.demo.domain.auth.service;


import com.example.demo.domain.auth.JWT.JWTTokenProvider;
import com.example.demo.domain.auth.repository.AuthSessionRepository;
import com.example.demo.domain.auth.repository.AuthUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthUserRepository authUserRepository;
    private final AuthSessionRepository authSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final JWTTokenProvider jwtTokenProvider;

    @Transactional
    public AuthResult login(String loginId, String password){
        var authUser = authUserRepository.findByLoginId(loginId)
                .orElseThrow(()-> unauthorized());
        if(authUser.getPasswordHash)
    }





    public record AuthResult(String accessToken, String refreshOpaque) {}

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }


}
