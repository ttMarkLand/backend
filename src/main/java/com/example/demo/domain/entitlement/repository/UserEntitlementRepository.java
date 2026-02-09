package com.example.demo.domain.entitlement.repository;

import com.example.demo.domain.entitlement.entity.UserEntitlement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserEntitlementRepository extends JpaRepository<UserEntitlement, Long> {

    boolean existsByCourseOrderItemId(Long courseOrderItemId);
}
