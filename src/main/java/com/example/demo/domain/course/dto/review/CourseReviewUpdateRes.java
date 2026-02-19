package com.example.demo.domain.course.dto.review;


public record CourseReviewUpdateRes(
        CourseReviewItemRes updated,
        CourseReviewSummaryRes summary
) {}
