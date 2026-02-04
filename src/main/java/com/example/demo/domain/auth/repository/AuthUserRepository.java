package com.example.demo.domain.auth.repository;

import com.example.demo.domain.auth.entity.AuthUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthUserRepository extends JpaRepository<AuthUser,Long> {
    Optional<AuthUser> findByLoginId(String loginId);


    Optional<AuthUser> findByUserId(Long id);

    boolean existsByLoginId(String email);
}
