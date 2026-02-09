package com.example.demo.domain.chat.dto;

public record ChatMessageAttachmentPayload(
        String s3Key,
        String fileName,
        Long fileSize,
        String contentType
) {}

