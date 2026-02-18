package com.example.demo.base.attachment.dto;

import jakarta.validation.constraints.*;

public record UploadPresignReq(

        @NotBlank String originalFileName,
        @NotBlank String purpose,
        String contentType,
        @NotNull @Positive Long fileSizeBytes,
        Integer durationSec
) {
}
