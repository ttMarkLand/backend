package com.example.demo.domain.order.dto;

public record OrderFailReq(
        String orderId,
        String paymentKey,
        String message
) {}