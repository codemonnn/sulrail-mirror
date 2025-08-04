package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum PlaceErrorCode implements ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "PL40000", "잘못된 요청입니다"),

    NOT_FOUND_PLACE_ID(HttpStatus.NOT_FOUND, "PL40401", "ID가 %s인 플레이스를 찾을 수 없습니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
