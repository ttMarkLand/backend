package com.example.demo.domain.order.dto;

public record OrderConfirmReq(
        String paymentKey,
        String orderId,
        Long amount
) {
}
