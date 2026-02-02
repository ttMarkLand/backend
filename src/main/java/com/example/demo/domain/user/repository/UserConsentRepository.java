package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.entity.UserConsent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserConsentRepository extends JpaRepository<UserConsent,Long> {

    Optional<UserConsent> findByUserIdAndPolicyId(Long userId, Long policyId);
    List<UserConsent> findAllByUserId(Long userId);
}
