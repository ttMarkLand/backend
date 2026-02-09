package com.example.demo.domain.order.dto;

public record OrderPrepareReq(
        Long courseId,
        Long couponId // nullable
) {}
