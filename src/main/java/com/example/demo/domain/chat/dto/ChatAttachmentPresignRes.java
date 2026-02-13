package com.example.demo.domain.chat.dto;

public record ChatAttachmentPresignRes(
        String uploadUrl,
        String s3Key
) {}
