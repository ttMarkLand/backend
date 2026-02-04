package com.example.demo.domain.course.dto;


import java.time.LocalDateTime;
import java.util.List;

public record PresignDownloadRes(
        List<Item> items
) {
    public record Item(
            Long attId,
            String url,
            LocalDateTime expiresAt,
            String contentType
    ) {}
}
