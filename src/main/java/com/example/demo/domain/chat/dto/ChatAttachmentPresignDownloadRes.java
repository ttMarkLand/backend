package com.example.demo.domain.chat.dto;

import java.time.Instant;
import java.util.List;

public record ChatAttachmentPresignDownloadRes(
        List<Item> items
) {
    public record Item(
            String s3Key,
            String url,
            Instant expiresAt
    ) {}
}