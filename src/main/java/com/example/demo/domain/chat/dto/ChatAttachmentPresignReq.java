package com.example.demo.domain.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChatAttachmentPresignReq(
        @NotNull @Positive Long roomId,
        @NotBlank String fileName,
        String contentType,
        @NotNull @Positive Long fileSizeBytes
) {}