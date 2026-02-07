package com.example.demo.domain.course.dto;

import java.util.List;

public record CourseListRes(
        List<CourseListDto> items
) {}
