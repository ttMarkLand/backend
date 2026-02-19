package com.example.demo.domain.coupon.dto;

import java.time.LocalDateTime;

public record CouponDetailRes(
        Long id,
        String name,
        int discount,
        LocalDateTime startDate,
        LocalDateTime expirationDate,
        Long courseId
) {
}
