package com.example.demo.domain.order.dto;

import com.example.demo.base.enums.OrderStatus;

import java.time.LocalDateTime;

public record OrderListRes(
        String orderCode, // 주문 번호
        Long userId, //주문 대상

        OrderStatus orderStatus,  // 주문 상태
        LocalDateTime orderedAt, //주문 일시

        Long totalAmount, // 총 금액
        Long discountAmount, // 할인 금액
        Long paidAmount, // 지불 금액

        Long couponId,           // 있으면 좋음(없으면 null)
        Long discountPercent,     // 퍼센트는 Integer가 보통

        String provider,       // pg
        String status,         // 결제 상태
        LocalDateTime paidAt   // 결제 일시

) {
}
