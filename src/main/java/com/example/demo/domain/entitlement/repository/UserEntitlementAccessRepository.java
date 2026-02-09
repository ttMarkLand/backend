package com.example.demo.domain.entitlement.repository;

import com.example.demo.domain.entitlement.entity.UserEntitlementAccess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserEntitlementAccessRepository extends JpaRepository<UserEntitlementAccess, Long> {
    Optional<UserEntitlementAccess> findByCourseIdAndUserId(Long courseId, Long userId);

    Optional<UserEntitlementAccess> findByCourseOrderItemId(Long courseOrderItemId);
}

