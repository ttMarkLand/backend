package com.example.demo.base.attachment.dto;

import jakarta.validation.constraints.*;

public record UploadChangeStatusReq(
        @NotNull @Positive Long stagingId,
        @NotBlank
        @Pattern(regexp = "(?i)complete|failed", message = "result must be 'complete' or 'failed'")
        String result
) {
}
