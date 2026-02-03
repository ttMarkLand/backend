package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.CourseSections;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseSectionRepository extends JpaRepository<CourseSections,Long> {
}
