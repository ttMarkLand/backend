package com.example.demo.domain.order.dto;

import lombok.Builder;

@Builder
public record CourseCartAddRes(
        Long courseId,
        int cartCount
) {
}
