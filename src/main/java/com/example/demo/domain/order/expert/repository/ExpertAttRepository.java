package com.example.demo.domain.order.expert.repository;

import com.example.demo.domain.order.expert.entity.ExpertAtt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpertAttRepository extends JpaRepository<ExpertAtt, Long> {
    List<ExpertAtt> findAllByExpertApplicationId(Long expertApplicationId);
}
