package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.CoursesCurriculum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoursesCurriculumRepository extends JpaRepository<CoursesCurriculum,Long> {
    List<CoursesCurriculum> findByCourseSectionIdInOrderBySortOrderAsc(List<Long> sectionIds);
}
