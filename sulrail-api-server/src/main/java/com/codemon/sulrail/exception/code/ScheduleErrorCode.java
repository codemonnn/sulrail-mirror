package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ScheduleErrorCode implements ErrorCode {
    NOT_FOUND_PLAN_ID(HttpStatus.NOT_FOUND, "SC40402", "ID가 %s인 플랜을 찾을 수 없습니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
