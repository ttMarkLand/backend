package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.CourseAtt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseAttRepository extends JpaRepository<CourseAtt, Long> {
    List<CourseAtt> findByCourseIdIn(List<Long> courseIds);

    List<CourseAtt> findAllByCourseId(Long courseId);
}
