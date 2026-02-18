package com.example.demo.domain.order.repository;

import com.example.demo.domain.order.entity.OrderItem;
import com.example.demo.domain.settlement.dto.SettlementAggregationDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    Optional<OrderItem> findFirstByOrderId(Long orderId);

    List<OrderItem> findByOrderId(Long orderId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from OrderItem oi where oi.orderId = :orderId")
    void deleteByOrderId(@Param("orderId") Long orderId);

    // 배치 조회 (N+1 방지)
    List<OrderItem> findByOrderIdIn(List<Long> orderIds);

    // Course fetch join을 통한 배치 조회
    @Query("""
                select i
                from OrderItem i
                left join fetch i.course c
                where i.orderId in :orderIds
            """)
    List<OrderItem> findByOrderIdInFetchCourse(Collection<Long> orderIds);

    // 강의명으로 주문 ID 검색
    @Query("""
                select distinct i.orderId
                from OrderItem i
                join i.order o
                left join i.course c
                where o.userId = :userId
                  and lower(c.courseName) like lower(concat('%', :q, '%'))
            """)
    List<Long> findOrderIdsByUserIdAndCourseTitleContains(Long userId, String q);

    @Query("SELECT new com.example.demo.domain.settlement.dto.SettlementAggregationDto(" +
            "   oi.course.user, " +
            "   SUM(oi.lineAmount) " +
            ") " +
            "FROM OrderItem oi " +
            "JOIN oi.order o " +
            "WHERE o.status = 'PAID' " +
            "  AND o.orderedAt BETWEEN :start AND :end " +
            "GROUP BY oi.course.user")
    List<SettlementAggregationDto> aggregateSalesByInstructor(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
