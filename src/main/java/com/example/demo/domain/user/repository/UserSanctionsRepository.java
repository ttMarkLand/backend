package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.entity.UserSanctions;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserSanctionsRepository extends JpaRepository<UserSanctions, Long> {
    // 특정 유저의 활성된 제재 중 가장 최신 1건 조회(내림차순)
    Optional<UserSanctions> findTopByUserIdAndReleasedAtIsNullOrderByExpiredAtDesc(Long userId);

    @Query("""
                select
                    u.id as userId,
                    u.nickname as nickname,
                    s.sanctionType as sanctionType,
                    s.expiredAt as expiredAt,
                    s.releasedAt as releasedAt,
                    s.reason as reason
                from UserSanctions s
                join s.user u
                where (:activeOnly = false or s.releasedAt is null)
                order by s.expiredAt desc
            """)
    Page<AdminUserSanctionListRow> findAdminSanctionList(
            @Param("activeOnly") boolean activeOnly,
            Pageable pageable
    );
}
