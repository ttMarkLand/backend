package com.example.demo.domain.course.dto.review;

public record CourseReviewDeleteRes(
        Long deletedReviewId,
        CourseReviewSummaryRes summary
) {}
