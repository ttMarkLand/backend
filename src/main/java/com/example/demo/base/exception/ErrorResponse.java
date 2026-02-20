package com.example.demo.base.exception;

import java.time.OffsetDateTime;
import java.util.List;

public record ErrorResponse(
        String code,              // 예: "LECTURE_FULL"
        String messageKey,        // i18n 키 (에러 코드와 동일)
        String message,           // 요청 Locale에 맞춘 메시지
        int status,
        String path,
        OffsetDateTime timestamp,
        List<FieldError> errors
) {
    public static ErrorResponse of(ErrorCode errorCode, String message, int status, String path) {
        return new ErrorResponse(
                errorCode.name(),
                errorCode.name(),
                message,
                status,
                path,
                OffsetDateTime.now(),
                List.of()
        );
    }

    public static ErrorResponse of(ErrorCode errorCode, String message, int status, String path, List<FieldError> errors) {
        return new ErrorResponse(
                errorCode.name(),
                errorCode.name(),
                message,
                status,
                path,
                OffsetDateTime.now(),
                errors == null ? List.of() : errors
        );
    }

    public record FieldError(String field, String reason) {}
}
