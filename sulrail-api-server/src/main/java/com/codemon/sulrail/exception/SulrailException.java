package com.codemon.sulrail.exception;

import com.codemon.sulrail.exception.code.ErrorCode;
import org.springframework.http.HttpStatus;

public class SulrailException extends RuntimeException {
    private final ErrorCode errorCode;
    private final String[] args;

    public SulrailException(ErrorCode errorCode, String... args) {
        this.errorCode = errorCode;
        this.args = args;
    }

    public HttpStatus getHttpStatus() {
        return this.errorCode.getHttpStatus();
    }

    public String getCode() {
        return this.errorCode.getCode();
    }

    public String getMessage() {
        return String.format(errorCode.getMessage(), (Object[]) args);
    }
}
