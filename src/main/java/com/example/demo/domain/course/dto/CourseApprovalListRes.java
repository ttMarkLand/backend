package com.example.demo.domain.course.dto;

import java.util.List;

public record CourseApprovalListRes(
        List<CourseApprovalItemDto> items
) {}
