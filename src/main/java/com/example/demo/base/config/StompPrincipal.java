package com.example.demo.base.config;

import java.security.Principal;

public class StompPrincipal implements Principal {
    private final Long userId; // 우리가 사용할 실제 PK

    public StompPrincipal(Long userId) { this.userId = userId; }

    @Override
    public String getName() { return String.valueOf(userId); } // 인터페이스 규격

    public Long getUserId() { return userId; } // 우리가 나중에 꺼내 쓸 메서드
}
