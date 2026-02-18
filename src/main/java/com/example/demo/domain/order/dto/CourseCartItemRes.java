package com.example.demo.domain.order.dto;

import com.example.demo.base.enums.LanguageCode;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record CourseCartItemRes(
        Long courseId,
        String courseName,
        Long price,
        LanguageCode languageCode,
        String creatorName,
        String thumbnailUrl,
        int qty,
        LocalDateTime addedAt

) {

}