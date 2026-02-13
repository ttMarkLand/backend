package com.example.demo.base.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.BindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1) 서비스에서 던진 비즈니스 예외 처리
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e, HttpServletRequest req) {
        ErrorCode code = e.getErrorCode();
        int status = code.status();

        ErrorResponse body = ErrorResponse.of(
                code,
                e.getMessage(),
                status,
                req.getRequestURI()
        );

        return ResponseEntity.status(status).body(body);
    }

    // [추가] IllegalArgumentException -> 400/403/404로 변환 (서비스 레이어에서 간단히 사용하기 위함)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e, HttpServletRequest req) {
        String msg = (e.getMessage() == null) ? "" : e.getMessage();

        ErrorCode code;
        if (msg.contains("FORBIDDEN")) {
            code = ErrorCode.FORBIDDEN;
        } else if (msg.contains("NOT_FOUND") || msg.contains("DELETED")) {
            code = ErrorCode.RESOURCE_NOT_FOUND;
        } else {
            code = ErrorCode.BAD_REQUEST;
        }

        ErrorResponse body = ErrorResponse.of(
                code,
                msg.isBlank() ? code.defaultMessage() : msg,
                code.status(),
                req.getRequestURI()
        );

        return ResponseEntity.status(code.status()).body(body);
    }

    // 2) @Valid 검증 실패 처리 (요청 DTO validation)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e, HttpServletRequest req) {

        List<ErrorResponse.FieldError> errors = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ErrorResponse.FieldError(fe.getField(), fe.getDefaultMessage()))
                .toList();

        ErrorResponse body = ErrorResponse.of(
                ErrorCode.VALIDATION_ERROR,
                ErrorCode.VALIDATION_ERROR.defaultMessage(),
                HttpStatus.BAD_REQUEST.value(),
                req.getRequestURI(),
                errors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // 3) multipart/@ModelAttribute 검증 실패 (폼 검증 용)
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(
            BindException ex,
            HttpServletRequest request
    ) {
        List<ErrorResponse.FieldError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> new ErrorResponse.FieldError(e.getField(), e.getDefaultMessage()))
                .toList();

        ErrorCode code = ErrorCode.VALIDATION_ERROR;

        return ResponseEntity.status(code.status())
                .body(ErrorResponse.of(
                        code,
                        "요청 값이 올바르지 않습니다.",
                        code.status(),
                        request.getRequestURI(),
                        errors
                ));
    }

    // (추가) ResponseStatusException은 status 그대로 반환
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException e, HttpServletRequest req) {
        int status = e.getStatusCode().value();

        HttpStatus hs = HttpStatus.resolve(status);
        String message = (e.getReason() != null && !e.getReason().isBlank())
                ? e.getReason()
                : (hs != null ? hs.getReasonPhrase() : "요청 처리 실패");

        // ErrorCode는 프로젝트 enum에 "UNAUTHORIZED" 같은 게 없을 수도 있어서 안전하게 fallback 처리
        ErrorCode code;
        if (hs != null) {
            try {
                code = ErrorCode.valueOf(hs.name()); // 예: UNAUTHORIZED, FORBIDDEN, NOT_FOUND...
            } catch (IllegalArgumentException ex) {
                code = ErrorCode.INTERNAL_ERROR;
            }
        } else {
            code = ErrorCode.INTERNAL_ERROR;
        }

        ErrorResponse body = ErrorResponse.of(
                code,
                message,
                status,
                req.getRequestURI()
        );

        return ResponseEntity.status(status).body(body);
    }

    // 4) 그 외 예상 못한 예외는 500으로 통일 (운영에서는 로그 꼭 남기기)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e, HttpServletRequest req) {
        // TODO: log.error("Unhandled exception", e);

        ErrorResponse body = ErrorResponse.of(
                ErrorCode.INTERNAL_ERROR,
                ErrorCode.INTERNAL_ERROR.defaultMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                req.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException e, HttpServletRequest req) {
        return ResponseEntity.status(404).body(
                ErrorResponse.of(ErrorCode.RESOURCE_NOT_FOUND, "리소스를 찾을 수 없습니다.", 404, req.getRequestURI())
        );
    }


}
