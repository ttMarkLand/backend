package com.example.demo.domain.order.repository;

import com.example.demo.base.enums.OrderStatus;
import com.example.demo.domain.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderCode(String orderCode);

    boolean existsByOrderCode(String orderCode);

    /**
     * ✅ (prepare용) 같은 유저 + 같은 강의 + PENDING 주문을 찾는다.
     * - CourseOrderItem과 join해서 courseId 조건을 건다.
     * - @Lock(PESSIMISTIC_WRITE)로 주문 row를 잠그고, Pageable로 1건만 조회.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                select o
                from Order o
                join com.example.demo.domain.order.entity.CourseOrderItem i
                  on i.orderId = o.id
                where o.userId = :userId
                  and o.status = :status
                  and i.courseId = :courseId
                order by o.id desc
            """)
    List<Order> findPendingByUserAndCourseForUpdate(
            @Param("userId") Long userId,
            @Param("courseId") Long courseId,
            @Param("status") OrderStatus status,
            Pageable pageable
    );

    /**
     * ✅ (confirm용) orderCode로 주문을 찾되, row 락을 건다.
     * - 동시에 confirm이 2번 들어오는 걸 직렬화해서 중복 처리 방지.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderCode = :orderCode")
    Optional<Order> findByOrderCodeForUpdate(@Param("orderCode") String orderCode);


}