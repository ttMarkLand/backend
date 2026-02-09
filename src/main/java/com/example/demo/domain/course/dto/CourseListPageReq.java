package com.example.demo.domain.course.dto;

import com.example.demo.base.enums.LanguageCode;
import com.example.demo.base.enums.Status;

import java.util.Set;

public record CourseListPageReq(
        int pageNumber,
        int pageSize,
        boolean statusFilterEnabled,
        Set<Status> statuses,
        String q,
        LanguageCode languageCode,
        Set<String> skills
) {}
