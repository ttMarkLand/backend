package com.example.demo.base.attachment.dto;

public record UploadPresignRes(
        Long stagingId,
        String uploadUrl,
        String s3Key
) {
}
