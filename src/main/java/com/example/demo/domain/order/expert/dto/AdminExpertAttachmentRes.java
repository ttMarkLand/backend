package com.example.demo.domain.order.expert.dto;

import java.time.LocalDateTime;

public record AdminExpertAttachmentRes(
        Long id,
        String originalFileName,
        String contentType,
        Long fileSizeBytes,
        String s3Key,
        String checksum,
        LocalDateTime createdAt
) {
}
