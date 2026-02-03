package com.example.demo.domain.course.dto;

import com.example.demo.base.enums.LanguageCode;

public record CourseDto(
        String courseName,
        String description,
        LanguageCode languageCode,
        Long price
) {
}
