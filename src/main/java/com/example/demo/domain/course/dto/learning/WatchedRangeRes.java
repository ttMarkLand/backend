package com.example.demo.domain.course.dto.learning;

import lombok.Builder;

@Builder
public record WatchedRangeRes(
        Integer startSec,
        Integer endSec
) {}
