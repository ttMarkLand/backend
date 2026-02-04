package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.LearningSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LearningSkillRepository extends JpaRepository<LearningSkill, Long> {
    List<LearningSkill> findByCourseIdIn(List<Long> courseIds);
}
