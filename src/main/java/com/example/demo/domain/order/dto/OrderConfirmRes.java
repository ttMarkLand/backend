package com.example.demo.domain.order.dto;

public record OrderConfirmRes(
        String orderId,
        String paymentKey,
        String status,
        Long approvedAmount
) {
}
