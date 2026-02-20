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

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderCode = :orderCode")
    Optional<Order> findByOrderCodeForUpdate(@Param("orderCode") String orderCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select o from Order o
            where o.userId = :userId
              and o.orderType = :orderType
              and o.scopeKey  = :scopeKey
              and o.status    = :status
            order by o.id desc
            """)
    List<Order> findPendingByUserAndScopeKeyForUpdate(
            @Param("userId") Long userId,
            @Param("orderType") String orderType,
            @Param("scopeKey") String scopeKey,
            @Param("status") OrderStatus status,
            Pageable pageable
    );

    List<Order> findByOrderedAtBetween(LocalDateTime earliestDate, LocalDateTime endOfToday);
}
