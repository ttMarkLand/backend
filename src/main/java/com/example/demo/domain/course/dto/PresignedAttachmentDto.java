package com.example.demo.domain.course.dto;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

public record PresignedAttachmentDto(
        Long attId,
        String url,
        LocalDateTime expiresAt,
        String contentType
) {}
