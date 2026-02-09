package com.example.demo.domain.auth.repository;

import com.example.demo.domain.auth.entity.UserRoles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRolesRepository extends JpaRepository<UserRoles, Long> {
    @Query("""
                select r.code
                from UserRoles ur
                join ur.role r
                where ur.userId = :userId
            """)
    List<String> findRoleCodesByUserId(@Param("userId") Long userId);
}
