package com.example.demo.domain.order.dto;

import com.example.demo.base.enums.OrderStatus;

import java.time.LocalDateTime;

public record SearchFilterReq(
        String status,
        String provider,
        String orderCode,
        LocalDateTime from,
        LocalDateTime to
) {
}

