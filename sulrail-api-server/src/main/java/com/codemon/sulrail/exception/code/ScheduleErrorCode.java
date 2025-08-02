package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ScheduleErrorCode implements ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "SC40000", "잘못된 요청입니다"),
    BAD_REQUEST_START_AFTER_END(HttpStatus.BAD_REQUEST, "SC40001", "스케줄 시작 날짜는 종료 날짜 이후일 수 없습니다"),

    FORBIDDEN(HttpStatus.FORBIDDEN, "SC40300", "권한이 없습니다"),

    NOT_FOUND_SCHEDULE_ID(HttpStatus.NOT_FOUND, "SC40401", "ID가 %s인 스케줄을 찾을 수 없습니다"),
    NOT_FOUND_PLAN_ID(HttpStatus.NOT_FOUND, "SC40402", "ID가 %s인 플랜을 찾을 수 없습니다"),

    ALREADY_DELETED(HttpStatus.CONFLICT, "SC40901", "ID가 %s인 스케줄은 이미 삭제되었습니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
