package com.example.demo.domain.course.dto;

import java.util.List;

public record CourseListPageRes(
        List<CourseListDto> items,
        PageMeta page
) {}
