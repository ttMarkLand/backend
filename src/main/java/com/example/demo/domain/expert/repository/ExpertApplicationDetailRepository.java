package com.example.demo.domain.expert.repository;

import com.example.demo.domain.expert.entity.ExpertApplicationDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpertApplicationDetailRepository extends JpaRepository<ExpertApplicationDetail, Long> {}
