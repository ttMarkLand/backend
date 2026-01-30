package com.example.demo.base.S3.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UploadPresignRes {
    private Long stagingId;
    private String uploadUrl;
    private String s3Key;
}