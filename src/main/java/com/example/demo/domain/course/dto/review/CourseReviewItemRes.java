package com.example.demo.domain.course.dto.review;

import java.time.LocalDateTime;

public record CourseReviewItemRes(
        Long reviewId,
        Long userId,
        String userName,
        int rating,
        String content,
        LocalDateTime createdAt,
        boolean mine
) {}
