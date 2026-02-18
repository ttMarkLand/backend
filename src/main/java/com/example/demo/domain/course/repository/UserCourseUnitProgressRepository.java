package com.example.demo.domain.course.repository;

import com.example.demo.domain.course.entity.UserCourseUnitProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserCourseUnitProgressRepository extends JpaRepository<UserCourseUnitProgress, Long> {

    Optional<UserCourseUnitProgress> findByUserIdAndCourseUnitId(Long userId, Long courseUnitId);

    List<UserCourseUnitProgress> findByUserIdAndCourseId(Long userId, Long courseId);

    List<UserCourseUnitProgress> findByUserIdAndCourseIdIn(Long userId, List<Long> courseIds);
}
