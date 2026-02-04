package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.LearningSkill;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LearningSkillRepository extends JpaRepository<LearningSkill, Long> {
}
