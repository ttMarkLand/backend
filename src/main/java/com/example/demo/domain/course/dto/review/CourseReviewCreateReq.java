package com.example.demo.domain.course.dto.review;

import jakarta.validation.constraints.*;

public record CourseReviewCreateReq(
        @NotNull
        @Min(1) @Max(5)
        Integer rating,

        @NotBlank
        @Size(min = 10, max = 200)
        String content
) {}
