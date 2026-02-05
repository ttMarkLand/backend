package com.example.demo.domain.course.dto;

public record CourseRejectReq(
        Long courseId,
        String reasonCode
) {
}
