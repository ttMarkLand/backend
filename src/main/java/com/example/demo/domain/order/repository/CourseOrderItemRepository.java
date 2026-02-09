package com.example.demo.domain.order.repository;

import com.example.demo.domain.order.entity.CourseOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CourseOrderItemRepository extends JpaRepository<CourseOrderItem, Long> {
    Optional<CourseOrderItem> findFirstByOrderId(Long orderId);
}
