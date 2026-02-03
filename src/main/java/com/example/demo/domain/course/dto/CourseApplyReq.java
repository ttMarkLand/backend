package com.example.demo.domain.course.dto;


import java.util.List;

public record CourseApplyReq(
        AttDto attachments,
        List<ChapterDto> chapters,
        CourseDto course,
        Long userId
) {
}
