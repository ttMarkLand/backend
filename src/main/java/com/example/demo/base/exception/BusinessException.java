package com.example.demo.base.exception;

public class BusinessException extends RuntimeException{
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.defaultMessage()); // 예외 메시지(=getMessage())
        this.errorCode = errorCode;        // 에러 분류(=getErrorCode())
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);                    // 커스텀 메시지로 getMessage() 세팅
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() { return errorCode; }
}
