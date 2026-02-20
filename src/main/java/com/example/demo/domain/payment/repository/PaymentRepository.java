package com.example.demo.domain.payment.repository;

import com.example.demo.domain.finance.dto.SalesStatResponse;
import com.example.demo.domain.finance.dto.SalesTrendResponse;
import com.example.demo.domain.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {


    List<Payment> findByOrderIdIn(List<Long> orderIds);

    boolean existsByProviderPaymentId(String paymentKey);


    @Query("select p from Payment p where p.orderId in :orderIds")
    List<Payment> findByOrderIdIn(@Param("orderIds") Collection<Long> orderIds);

    @Query("""
                SELECT new com.example.demo.domain.finance.dto.SalesStatResponse(
                    oi.course.courseName,
                    COALESCE(SUM(oi.lineAmount), 0L),
                    COUNT(DISTINCT oi.orderId)
                )
                FROM OrderItem oi, Payment p
                WHERE oi.orderId = p.orderId
                  AND p.status = 'DONE'
                  AND p.completedAt IS NOT NULL
                  AND oi.courseId IS NOT NULL
                  AND (:from IS NULL OR p.completedAt >= :from)
                  AND (:to   IS NULL OR p.completedAt <  :to)
                GROUP BY oi.course.courseName
                ORDER BY COALESCE(SUM(oi.lineAmount), 0L) DESC
            """)
    List<SalesStatResponse> findSalesStatisticsByCourse(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );


    @Query("""
                SELECT new com.example.demo.domain.finance.dto.SalesTrendResponse(
                    YEAR(p.completedAt),
                    MONTH(p.completedAt),
                    COALESCE(SUM(oi.lineAmount), 0L)
                )
                FROM OrderItem oi, Payment p
                WHERE oi.orderId = p.orderId
                  AND p.status = 'DONE'
                  AND p.completedAt IS NOT NULL
                  AND oi.courseId IS NOT NULL
                  AND (:from IS NULL OR p.completedAt >= :from)
                  AND (:to   IS NULL OR p.completedAt <  :to)
                GROUP BY YEAR(p.completedAt), MONTH(p.completedAt)
                ORDER BY YEAR(p.completedAt) ASC, MONTH(p.completedAt) ASC
            """)
    List<SalesTrendResponse> findMonthlySalesTrend(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    Optional<Payment> findFirstByOrderIdOrderByCompletedAtDesc(Long id);
}
