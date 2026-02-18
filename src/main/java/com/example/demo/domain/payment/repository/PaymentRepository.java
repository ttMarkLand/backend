package com.example.demo.domain.payment.repository;

import com.example.demo.domain.finance.dto.SalesStatResponse;
import com.example.demo.domain.payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {


    List<Payment> findByOrderIdIn(List<Long> orderIds);

    boolean existsByProviderPaymentId(String paymentKey);

    @Query("select p from Payment p where p.orderId in :orderIds")
    List<Payment> findByOrderIdIn(@Param("orderIds") Collection<Long> orderIds);

    @Query("SELECT new com.langlearn.dto.SalesStatResponse(p.course.title, SUM(p.amount), COUNT(p)) " +
            "FROM Payment p " +
            "WHERE p.status = 'PAID' " + // 결제 완료된 건만 집계
            "GROUP BY p.course.title " +
            "ORDER BY SUM(p.amount) DESC")
    List<SalesStatResponse> findSalesStatisticsByCourse();
}
