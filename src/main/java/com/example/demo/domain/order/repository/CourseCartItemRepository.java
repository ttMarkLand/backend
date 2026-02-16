package com.example.demo.domain.order.repository;

import com.example.demo.domain.order.entity.CourseCartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseCartItemRepository extends JpaRepository<CourseCartItem, Long> {
    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    long countByUserId(Long userId);

    List<CourseCartItem> findByUserIdOrderByCreatedAtDesc(Long userId);

    void deleteByUserIdAndCourseId(Long userId, Long courseId);
}
