package com.example.demo.domain.order.expert.repository;

import com.example.demo.domain.order.expert.entity.ExpertApplication;
import com.example.demo.base.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface ExpertApplicationRepository extends JpaRepository<ExpertApplication, Long> {
    /*
    - 중복 신청 방지
    - 유저의 전문가 신청이 PENDING 상태로 DB에 남아있다면 차단
     */
    boolean existsByUserIdAndStatusIn(Long userId, Collection<Status> statuses);

    /*
    - 사용자 최신 신청 1건 조회
    - "내 신청 상태" 화면에서 최근 건 보여줄 때 사용
    */
    Optional<ExpertApplication> findTopByUserIdOrderBySubmittedAtDesc(Long userId);

    /*
    - 보안용 단건 조회
    - 내 신청 상세 => id + userId
    */
    Optional<ExpertApplication> findByIdAndUserId(Long id, Long userId);
}
