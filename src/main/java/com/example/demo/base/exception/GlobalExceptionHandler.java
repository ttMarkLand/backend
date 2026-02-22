package com.example.demo.base.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.RequestContextUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.BindException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private String resolveMessage(HttpServletRequest request, String messageKey, String fallback) {
        try {
            java.util.Locale locale = RequestContextUtils.getLocale(request);
            return messageSource.getMessage(messageKey, null, fallback, locale);
        } catch (Exception e) {
            return fallback;
        }
    }

    // 1) 서비스에서 던진 비즈니스 예외 처리
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e, HttpServletRequest req) {
        ErrorCode code = e.getErrorCode();
        int status = code.status();
        String message = resolveMessage(req, code.name(), e.getMessage());

        ErrorResponse body = ErrorResponse.of(code, message, status, req.getRequestURI());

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

        String resolved = msg.isBlank() ? resolveMessage(req, code.name(), code.defaultMessage()) : resolveMessage(req, code.name(), msg);
        ErrorResponse body = ErrorResponse.of(code, resolved, code.status(), req.getRequestURI());

        return ResponseEntity.status(code.status()).body(body);
    }

    // 2) @Valid 검증 실패 처리 (요청 DTO validation)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e, HttpServletRequest req) {
        List<ErrorResponse.FieldError> errors = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ErrorResponse.FieldError(fe.getField(), fe.getDefaultMessage()))
                .toList();

        String message = resolveMessage(req, ErrorCode.VALIDATION_ERROR.name(), ErrorCode.VALIDATION_ERROR.defaultMessage());
        ErrorResponse body = ErrorResponse.of(
                ErrorCode.VALIDATION_ERROR,
                message,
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
        String message = resolveMessage(request, code.name(), code.defaultMessage());

        return ResponseEntity.status(code.status())
                .body(ErrorResponse.of(code, message, code.status(), request.getRequestURI(), errors));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException e, HttpServletRequest req) {
        ErrorCode code = ErrorCode.FORBIDDEN;
        String fallback = (e.getMessage() == null || e.getMessage().isBlank()) ? code.defaultMessage() : e.getMessage();
        String message = resolveMessage(req, code.name(), fallback);

        return ResponseEntity.status(code.status())
                .body(ErrorResponse.of(code, message, code.status(), req.getRequestURI()));
    }

    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAuthMissing(AuthenticationCredentialsNotFoundException e, HttpServletRequest req) {
        ErrorCode code = ErrorCode.UNAUTHORIZED;
        String fallback = (e.getMessage() == null || e.getMessage().isBlank()) ? code.defaultMessage() : e.getMessage();
        String message = resolveMessage(req, code.name(), fallback);

        return ResponseEntity.status(code.status())
                .body(ErrorResponse.of(code, message, code.status(), req.getRequestURI()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException e, HttpServletRequest req) {
        ErrorCode code = ErrorCode.RESOURCE_NOT_FOUND;
        String message = resolveMessage(req, code.name(), code.defaultMessage());

        return ResponseEntity.status(code.status())
                .body(ErrorResponse.of(code, message, code.status(), req.getRequestURI()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatus(ResponseStatusException e, HttpServletRequest req) {
        ErrorCode code;
        int status = e.getStatusCode().value();

        // 상태 코드에 맞춰 매핑
        if (status == HttpStatus.UNAUTHORIZED.value()) {
            code = ErrorCode.UNAUTHORIZED; // ErrorCode에 UNAUTHORIZED가 정의되어 있다고 가정
        } else if (status == HttpStatus.FORBIDDEN.value()) {
            code = ErrorCode.FORBIDDEN;
        } else if (status == HttpStatus.NOT_FOUND.value()) {
            code = ErrorCode.RESOURCE_NOT_FOUND;
        } else if (status == HttpStatus.BAD_REQUEST.value()) {
            code = ErrorCode.BAD_REQUEST;
        } else {
            code = ErrorCode.INTERNAL_ERROR;
        }

        // 예외 메시지가 있으면 사용하고, 없으면 기본 메시지 사용
        String reason = e.getReason();
        String fallback = (reason == null || reason.isBlank()) ? code.defaultMessage() : reason;
        String message = resolveMessage(req, code.name(), fallback);

        ErrorResponse body = ErrorResponse.of(code, message, status, req.getRequestURI());

        return ResponseEntity.status(status).body(body);
    }



    // 4) 그 외 예상 못한 예외는 500으로 통일 (운영에서는 로그 꼭 남기기)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e, HttpServletRequest req) {
        // TODO: log.error("Unhandled exception", e);

        ErrorCode code = ErrorCode.INTERNAL_ERROR;
        String message = resolveMessage(req, code.name(), code.defaultMessage());
        ErrorResponse body = ErrorResponse.of(code, message, HttpStatus.INTERNAL_SERVER_ERROR.value(), req.getRequestURI());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

}
