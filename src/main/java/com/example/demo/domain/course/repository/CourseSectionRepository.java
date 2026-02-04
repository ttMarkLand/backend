package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.CourseSections;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseSectionRepository extends JpaRepository<CourseSections,Long> {
    List<CourseSections> findByCourseIdInOrderBySortOrderAsc(List<Long> courseIds);
}
