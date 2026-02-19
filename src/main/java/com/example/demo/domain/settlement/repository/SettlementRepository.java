package com.example.demo.domain.settlement.repository;

import com.example.demo.domain.settlement.entity.Settlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    // 특정 기간, 특정 강사의 정산 내역이 이미 존재하는지 확인 (중복 생성 방지)
    boolean existsByInstructorIdAndPeriodStart(Long instructorId, LocalDate periodStart);

    // [목록 조회용] 특정 기간(월)에 해당하는 정산 내역 조회 (최신순 정렬 권장)
    List<Settlement> findAllByPeriodStartBetweenOrderByIdDesc(LocalDate start, LocalDate end);

    // [전체 조회용]
    List<Settlement> findAllByOrderByIdDesc();

    Long countByStatus(String pending);
}
