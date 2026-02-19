package com.example.demo.domain.course.dto.review;

public record CourseReviewCreateRes(
        CourseReviewItemRes created,
        CourseReviewSummaryRes summary
) {}
