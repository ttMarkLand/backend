package com.example.demo.domain.auth.repository;

import com.example.demo.base.enums.ROLE;
import com.example.demo.domain.auth.entity.Roles;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolesRepository extends JpaRepository<Roles, Long> {
    Optional<Roles> findByCode(ROLE role);
}
