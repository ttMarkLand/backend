package com.example.demo.base.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    // 400
    VALIDATION_ERROR(400, "요청 값이 올바르지 않습니다."),
    BAD_REQUEST(400, "잘못된 요청입니다."),

    // 401 / 403
    UNAUTHORIZED(401, "인증이 필요합니다."),
    FORBIDDEN(403, "권한이 없습니다."),

    // 404
    USER_NOT_FOUND(404, "사용자를 찾을 수 없습니다."),
    COURSE_NOT_FOUND(404, "강의를 찾을 수 없습니다."),
    COURSE_REQUEST_NOT_FOUND(404, "강의 신청을 찾을 수 없습니다."),
    RESOURCE_NOT_FOUND(404, "리소스를 찾을 수 없습니다."),
    FILE_NOT_FOUND(404, "파일을 찾을 수 없습니다."),
    COUPON_NOT_FOUND(404, "쿠폰을 찾을 수 없습니다."),
    COURSE_UNIT_NOT_FOUND(404, "회차를 찾을 수 없습니다."),
    LEARNING_PROGRESS_NOT_FOUND(404, "학습 진행 정보를 찾을 수 없습니다."),
    REVIEW_NOT_FOUND(404, "리뷰를 찾을 수 없습니다."),

    // 409
    CONFLICT(409, "충돌이 발생했습니다."),
    EXIST_COUPON(409, "이미 발급 받은 쿠폰입니다."),
    COURSE_ALREADY_IN_CART(409, "이미 장바구니에 담겨 있습니다."), // 409
    COURSE_ALREADY_OWNED(409, "이미 구매한 강의입니다."), // 409


    // 500
    INTERNAL_ERROR(500, "서버 오류가 발생했습니다."),
    SAME_AS_OLD_PASSWORD(600, "이미 사용했던 비밀번호 입니다."),

    // 번역 API (400/429/500)
    TRANSLATE_TOO_LONG(400, "번역 요청 텍스트가 너무 깁니다."),
    TRANSLATE_RATE_LIMIT(429, "번역 요청 한도를 초과했습니다. 잠시 후 다시 시도해 주세요."),
    TRANSLATE_FAILED(500, "번역에 실패했습니다.");


    private final int status;
    private final String defaultMessage;

    ErrorCode(int status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public int status() {
        return status;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
