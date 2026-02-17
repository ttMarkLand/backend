package com.example.demo.domain.order.dto;

import java.util.List;

public record CartOrderPrepareReq(
        List<Long> courseIds,
        Long couponId
) {
}
