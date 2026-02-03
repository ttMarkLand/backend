package com.example.demo.domain.auth.JWT;

import com.example.demo.domain.user.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final User user; // DB에서 조회한 회원정보

    public CustomUserDetails(User user) { // 생성자
        this.user = user;
    }

    public Long getId(){
        return user.getId();
    }

    // 필수 오버라이드 메서드들 (냅두기)
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return "";
    }
}
