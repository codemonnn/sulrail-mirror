package com.codemon.sulrail.exception.code;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum CustomPlanErrorCode implements ErrorCode {

    BAD_REQUEST(HttpStatus.BAD_REQUEST, "CP40000", "잘못된 요청입니다"),
    BAD_REQUEST_EMPTY_TITLE(HttpStatus.BAD_REQUEST, "CP40001", "커스텀 플랜의 제목은 비어 있을 수 없습니다"),
    BAD_REQUEST_DATE_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "CP40003", "플랜 날짜는 스케줄 시작일(%s)과 종료일(%s) 사이여야 합니다"),

    FORBIDDEN(HttpStatus.FORBIDDEN, "CP40300", "권한이 없습니다"),

    NOT_FOUND_PLAN_ID(HttpStatus.NOT_FOUND, "CP40401", "ID가 %s인 플랜을 찾을 수 없습니다"),
    NOT_FOUND_SCHEDULE_ID(HttpStatus.NOT_FOUND, "CP40402", "ID가 %s인 스케줄을 찾을 수 없습니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
