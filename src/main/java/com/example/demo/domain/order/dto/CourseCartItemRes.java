package com.example.demo.domain.order.dto;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CourseCartItemRes(
        Long courseId,
        String courseName,
        Long price,
        String languageCode,
        String creatorName,
        String thumbnailUrl,
        int qty,
        LocalDateTime addedAt

) {

}