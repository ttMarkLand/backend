package com.example.demo.domain.report.repository;

import com.example.demo.domain.report.entity.UserReportEvidence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserReportEvidenceRepository extends JpaRepository<UserReportEvidence, Long> {
    // 추후에 관리자/상세/내역 만들 때 그때 필요한 조회 메서드를 추가 (02/11 작성)
    List<UserReportEvidence> findAllByReportIdOrderByCreatedAtAsc(Long reportId);
}
