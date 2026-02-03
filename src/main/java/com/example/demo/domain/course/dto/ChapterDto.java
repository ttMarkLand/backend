package com.example.demo.domain.course.dto;

import java.util.List;

public record ChapterDto (
        Long order,
        String  title,
        List<Long> contentStagingIds
){
}
