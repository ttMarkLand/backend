package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.CourseAtt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseAttRepository extends JpaRepository<CourseAtt, Long> {
}
