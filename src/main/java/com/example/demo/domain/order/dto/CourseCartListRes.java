package com.example.demo.domain.order.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record CourseCartListRes(
        List<CourseCartItemRes> items,
        List<Long> courseIds,   // 바로 /cart/prepare에 넣을 수 있게 같이 내려줌
        int totalCount,
        long totalAmount
) {
}
