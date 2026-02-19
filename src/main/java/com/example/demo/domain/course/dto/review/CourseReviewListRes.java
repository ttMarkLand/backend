package com.example.demo.domain.course.dto.review;

import java.util.List;

public record CourseReviewListRes(
        CourseReviewSummaryRes summary,
        List<CourseReviewItemRes> items,
        Long nextCursor
) {}