package com.example.demo.domain.auth.repository;

import com.example.demo.domain.auth.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthSessionRepository extends JpaRepository<AuthSession,Long>
{
}
