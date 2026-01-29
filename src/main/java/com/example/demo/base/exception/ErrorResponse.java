package com.example.demo.base.exception;

import java.time.OffsetDateTime;
import java.util.List;

public record ErrorResponse(
        String code,              // 예: "LECTURE_FULL"
        String message,           // 예: "정원 초과입니다."
        int status,               // 예: 409
        String path,              // 예: "/lectures/apply"
        OffsetDateTime timestamp, // 발생 시각
        List<FieldError> errors   // validation 에러 목록(없으면 빈 리스트)
) {
    public static ErrorResponse of(ErrorCode errorCode, String message, int status, String path) {
        return new ErrorResponse(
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
                message,
                status,
                path,
                OffsetDateTime.now(),
                errors == null ? List.of() : errors
        );
    }

    public record FieldError(String field, String reason) {}
}
