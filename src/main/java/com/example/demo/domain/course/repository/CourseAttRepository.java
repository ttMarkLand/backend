package com.example.demo.domain.course.repository;

import com.example.demo.base.enums.AttPurpose;
import com.example.demo.domain.course.entity.CourseAtt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseAttRepository extends JpaRepository<CourseAtt, Long> {
    List<CourseAtt> findByCourseIdIn(List<Long> courseIds);

    List<CourseAtt> findAllByCourseId(Long courseId);

    Optional<CourseAtt> findTop1ByCoursesCurriculumIdAndAttPurposeOrderByIdDesc(Long coursesCurriculumId, AttPurpose attPurpose);

    List<CourseAtt> findByCourseIdAndAttPurpose(Long courseId, AttPurpose attPurpose);

    List<CourseAtt> findByCourseIdInAndAttPurpose(List<Long> courseIds, AttPurpose attPurpose);
}
