package com.example.demo.domain.course.dto;

public record CourseRatingAgg(
        Long courseId,
        Double avgStar,
        Long reviewCount
) {}
