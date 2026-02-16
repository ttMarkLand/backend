package com.example.demo.domain.order.dto;

import java.util.List;

public record OrderConfirmReq(
        String paymentKey,
        String orderId,
        Long amount,
        List<CourseCouponReq> courseCoupons
) {
    public record CourseCouponReq(
            Long courseId,
            Long couponId
    ) {}
}
