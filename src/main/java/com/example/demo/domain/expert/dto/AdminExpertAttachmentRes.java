package com.example.demo.domain.expert.dto;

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
