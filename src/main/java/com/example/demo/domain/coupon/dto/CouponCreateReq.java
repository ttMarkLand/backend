package com.example.demo.domain.coupon.dto;

import java.time.LocalDateTime;

public record CouponCreateReq(
        String name,
        LocalDateTime startDate,
        LocalDateTime expireDate,
        int discount,
        Long courseId
) {
}
