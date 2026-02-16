package com.example.demo.domain.order.dto;

public record MentoringOrderPrepareReq(
        Long mentoringPostId,
        Long couponId
) {
}
