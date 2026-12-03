package com.inspirecamp7.myspringboot4lab.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private String message;
    private HttpStatus httpStatus;

    public BusinessException(String message) {
        // 상태 코드를 지정하지 않으면 417
        this(message, HttpStatus.EXPECTATION_FAILED);
    }

    public BusinessException(String message, HttpStatus httpStatus) {
        super(message);
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public BusinessException(ErrorCode errorCode, Object... args) {
        this(
                errorCode.formatMessage(args),
                errorCode.getHttpStatus()
        );
    }
}