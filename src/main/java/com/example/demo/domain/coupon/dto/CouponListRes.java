package com.example.demo.domain.coupon.dto;

import com.example.demo.base.enums.CouponStatus;

import java.time.LocalDateTime;

public record CouponListRes(
        Long couponId,
        Long couponCartId,
        String name,
        int discount
) {
}
