package com.example.demo.domain.user.repository;

import com.example.demo.domain.user.entity.UserSanctions;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserSanctionsRepository extends JpaRepository<UserSanctions, Long> {

    /**
     * (기존 유지) 특정 유저의 releasedAt=null 중 가장 최신 1건
     * - 주의: expiredAt이 이미 지난 row도 잡힐 수 있음 (호환성 유지 목적)
     */
    Optional<UserSanctions> findTopByUserIdAndReleasedAtIsNullOrderByExpiredAtDesc(Long userId);

    /**
     * (추가) "진짜 활성(active)" 제재 1건
     * - releasedAt is null AND expiredAt > now
     */
    @Query("""
        select s
        from UserSanctions s
        where s.userId = :userId
          and s.releasedAt is null
          and s.expiredAt > :now
        order by s.expiredAt desc
    """)
    Optional<UserSanctions> findTopActiveByUserId(
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    /**
     * (추가) 자동 만료 배치를 위한 만료 대상 ID 조회
     * - releasedAt is null AND expiredAt <= now
     * - Pageable로 배치 사이즈 조절
     */
    @Query("""
        select s.id
        from UserSanctions s
        where s.releasedAt is null
          and s.expiredAt <= :now
        order by s.expiredAt asc
    """)
    List<Long> findExpiredIds(
            @Param("now") LocalDateTime now,
            Pageable pageable
    );

    /**
     * (수정) 관리자 제재 목록 조회
     * - activeOnly=true일 때: releasedAt is null 이면서 expiredAt > now 인 것만 "활성"로 간주
     * - 즉, expiredAt이 이미 지났는데 releasedAt이 null인 row가 active 탭에 남지 않게 정합성 보장
     */
    @Query("""
        select
            u.id as userId,
            u.nickname as nickName,
            s.sanctionType as sanctionType,
            s.startedAt as startedAt,
            s.expiredAt as expiredAt,
            s.releasedAt as releasedAt,
            s.reason as reason
        from UserSanctions s
        join s.user u
        where (
            :activeOnly = false
            or (
                s.releasedAt is null
                and (s.expiredAt is null or s.expiredAt > :now)
            )
        )
        order by s.expiredAt desc
    """)
    Page<AdminUserSanctionListRow> findAdminSanctionList(
            @Param("activeOnly") boolean activeOnly,
            @Param("now") LocalDateTime now,
            Pageable pageable
    );
}
