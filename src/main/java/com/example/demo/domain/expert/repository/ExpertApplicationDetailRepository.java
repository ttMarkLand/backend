package com.example.demo.domain.expert.repository;

import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpertApplicationDetailRepository extends JpaRepository<ExpertApplicationDetail, Long> {
    /*
    - PK가 expert_application_id => findbyId 대신 expert_application_id로 구성
    */
    Optional<ExpertApplicationDetail> findByExpertApplicationId(Long expertApplicationId);

    boolean existsByExpertApplicationId(Long expertApplicationId);
}
