package com.example.demo.domain.order.repository;

import com.example.demo.domain.order.entity.CourseOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CourseOrderItemRepository extends JpaRepository<CourseOrderItem, Long> {
    Optional<CourseOrderItem> findFirstByOrderId(Long orderId);

    @Query("""
                select i
                from CourseOrderItem i
                join fetch i.course c
                where i.orderId in :orderIds
            """)
    List<CourseOrderItem> findByOrderIdInFetchCourse(Collection<Long> orderIds);

    @Query("""
                select distinct i.orderId
                from CourseOrderItem i
                join i.order o
                join i.course c
                where o.userId = :userId
                  and lower(c.courseName) like lower(concat('%', :q, '%'))
            """)
    List<Long> findOrderIdsByUserIdAndCourseTitleContains(Long userId, String q);

    List<CourseOrderItem> findByOrderIdIn(List<Long> orderIds);
}
