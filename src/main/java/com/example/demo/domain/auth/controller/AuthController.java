package com.example.demo.domain.auth.controller;


import com.example.demo.base.config.CookieProperties;
import com.example.demo.domain.auth.DTO.LoginRequest;
import com.example.demo.domain.auth.DTO.LoginResponse;
import com.example.demo.domain.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final CookieProperties cookieProps;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req){
    var result = authService.login(req.loginId(), req.password());
    return null;

    }



}
