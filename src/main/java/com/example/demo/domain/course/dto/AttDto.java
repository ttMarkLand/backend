package com.example.demo.domain.course.dto;

import java.util.List;

public record AttDto(
        List<Long> contentStagingIds,
        Long introVideoStagingId,
        Long thumbnailStagingId
) {
}
