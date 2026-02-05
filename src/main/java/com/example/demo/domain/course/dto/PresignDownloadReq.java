package com.example.demo.domain.course.dto;

import java.util.List;

public record PresignDownloadReq(
        List<Long> attIds
) {}
