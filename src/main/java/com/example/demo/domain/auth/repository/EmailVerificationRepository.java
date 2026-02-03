package com.example.demo.domain.auth.repository;

import com.example.demo.domain.auth.entity.EmailVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {
    Optional<EmailVerification> findTopByEmailAndCodeOrderByExpiredAtDesc(String email, String code);
}
