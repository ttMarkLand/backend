package com.example.demo.domain.auth.repository;

import com.example.demo.base.enums.ROLE;
import com.example.demo.domain.auth.entity.UserRoles;
import com.example.demo.domain.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    // ROLE_USER "만" 가진 유저
    @Query("""
        select ur.user
            from UserRoles ur
            where ur.role.code = :roleCode
              and ur.user.deletedAt is null
              and not exists (
                  select 1
                  from UserRoles other
                  where other.user = ur.user
                    and other.role.code <> :roleCode
              )
              and (
                    (:email is not null and coalesce(ur.user.email, '') like concat('%', :email, '%'))
                 or (:address is not null and coalesce(ur.user.address, '') like concat('%', :address, '%'))
              )
        """)
    Page<User> searchOnlyRoleUserByEmailOrAddress(
            @Param("roleCode") ROLE roleCode,
            @Param("email") String email,
            @Param("address") String address,
            Pageable pageable
    );
}
