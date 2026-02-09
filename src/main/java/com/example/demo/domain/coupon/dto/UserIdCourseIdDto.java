package com.example.demo.domain.coupon.dto;

import lombok.Builder;

public record UserIdCourseIdDto(
        Long userId,
        Long courseId

) {

    @Builder
    public UserIdCourseIdDto(Long userId, Long courseId) {
        this.userId = userId;
        this.courseId = courseId;
    }
}
