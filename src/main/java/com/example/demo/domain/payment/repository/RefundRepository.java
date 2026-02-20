package com.example.demo.domain.payment.repository;

import com.example.demo.base.enums.Status;
import com.example.demo.domain.payment.entity.Refund;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefundRepository extends JpaRepository<Refund, Long> {
    boolean existsByOrderIdAndStatus(Long id, Status status);

    Page<Refund> findByStatus(Status status, Pageable pageable);

    @Query("SELECT r FROM Refund r " +
            "JOIN FETCH r.order o " +
            "JOIN FETCH r.payment p " +
            "WHERE r.status = :status")
    Page<Refund> findByStatusWithOrderAndPayment(@Param("status") Status status, Pageable pageable);
}
