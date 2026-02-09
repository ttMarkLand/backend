package com.example.demo.domain.order.dto;

public record OrderPrepareRes(
        String orderId,   // = orderCode (Toss orderId)
        Long amount,      // = paidAmount
        String orderName, // 프론트 표시용
        Long courseId,
        Long couponId
) {
}
