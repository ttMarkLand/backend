package com.example.demo.domain.order.repository;

import com.example.demo.domain.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    Optional<OrderItem> findFirstByOrderId(Long orderId);

    List<OrderItem> findByOrderId(Long orderId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from OrderItem oi where oi.orderId = :orderId")
    void deleteByOrderId(@Param("orderId") Long orderId);
}
