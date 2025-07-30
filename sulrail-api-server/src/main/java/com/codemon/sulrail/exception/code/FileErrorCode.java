package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum FileErrorCode implements ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "FI40000", "잘못된 요청입니다"),

    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "FI50000", "알 수 없는 오류가 발생햇습니다"),
    STORE_FAILURE(HttpStatus.INTERNAL_SERVER_ERROR, "FI50001", "파일 저장에 실패하였습니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
