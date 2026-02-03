package com.example.demo.base.attachment.dto;

import jakarta.validation.constraints.*;

public record UploadPresignReq(
        @NotNull Long uploadBy,                 // TODO: 로그인 붙이면 서버에서 뽑도록 변경
        @NotBlank String originalFileName,
        @NotBlank String purpose,
        String contentType,
        @NotNull @Positive Long fileSizeBytes
) {
}
