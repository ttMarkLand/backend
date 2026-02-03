package com.example.demo.domain.auth.JWT;

import com.example.demo.domain.user.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final User user; // DB에서 조회한 회원정보
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.user = user;
        this.authorities = List.of();
    }

    public CustomUserDetails(User user, Collection<? extends GrantedAuthority> authorities) {
        this.user = user;
        this.authorities = (authorities == null) ? List.of() : authorities;
    }

    public Long getId() {
        return user.getId();
    }

    // ===== UserDetails 필수 메서드 =====

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        // 너 User 엔티티에 password 필드가 있으면 그걸로 바꿔라.
        // return user.getPassword();
        return "";
    }

    @Override
    public String getUsername() {
        // 너 User 엔티티에 email/username 같은 게 있으면 그걸로 바꿔라.
        // return user.getEmail();
        return String.valueOf(user.getId());
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
