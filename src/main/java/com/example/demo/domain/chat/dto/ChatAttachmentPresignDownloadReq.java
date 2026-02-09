package com.example.demo.domain.chat.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record ChatAttachmentPresignDownloadReq(
        @NotNull @Positive Long roomId,
        @NotEmpty List<String> s3Keys
) {}