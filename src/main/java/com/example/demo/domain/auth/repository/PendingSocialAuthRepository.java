package com.example.demo.domain.auth.repository;

import com.example.demo.domain.auth.entity.PendingSocialAuth;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PendingSocialAuthRepository extends JpaRepository<PendingSocialAuth, Long> {
    Optional<PendingSocialAuth> findByTokenHash(String tokenHash);
}
