package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.entity.UserConsent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserConsentRepository extends JpaRepository<UserConsent,Long> {
}
