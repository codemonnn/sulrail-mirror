package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ScheduleErrorCode implements ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "SC40000", "잘못된 요청입니다"),
    BAD_REQUEST_START_AFTER_END(HttpStatus.BAD_REQUEST, "SC40001", "시작 날짜는 종료 날짜 이후일 수 없습니다"),
    BAD_REQUEST_DATE_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "SC40002", "플랜 날짜는 스케줄 시작일(%s)과 종료일(%s) 사이여야 합니다"),
    BAD_REQUEST_INVALID_PLAN_TYPE(HttpStatus.BAD_REQUEST, "SC40003", "요청한 플랜의 유형과 데이터가 일치하지 않습니다"),
    BAD_REQUEST_TRAIN_ARRIVE_TIME(HttpStatus.BAD_REQUEST, "SC40004", "기차 도착 시간은 출발 시간 이전이거나 1일 이상 차이날 수 없습니다"),
    BAD_REQUEST_PLAN_SCHEDULE_MISMATCH(HttpStatus.BAD_REQUEST, "SC40005", "앵커 플랜은 다른 스케줄의 플랜일 수 없습니다"),
    BAD_REQUEST_SAME_PLAN_AND_ANCHOR(HttpStatus.BAD_REQUEST, "SC40006", "플랜과 앵커 플랜은 동일할 수 없습니다"),
    BAD_REQUEST_DIFFERENT_DATE_FROM_ANCHOR(HttpStatus.BAD_REQUEST, "SC40007", "플랜과 앵커 플랜의 날짜는 다를 수 없습니다"),
    BAD_REQUEST_TRAIN_GRADE(HttpStatus.BAD_REQUEST, "SC4008", "기차 등급이 유효하지 않습니다"),

    FORBIDDEN(HttpStatus.FORBIDDEN, "SC40300", "권한이 없습니다"),
    FORBIDDEN_NOT_OWNER(HttpStatus.FORBIDDEN, "SC40301", "여행의 주인이 아닙니다"),

    NOT_FOUND_SCHEDULE_ID(HttpStatus.NOT_FOUND, "SC40401", "ID가 %s인 스케줄을 찾을 수 없습니다"),
    NOT_FOUND_PLAN_ID(HttpStatus.NOT_FOUND, "SC40402", "ID가 %s인 플랜을 찾을 수 없습니다"),
    NOT_FOUND_PLACE_ID(HttpStatus.NOT_FOUND, "SC40403", "ID가 %s인 플레이스를 찾을 수 없습니다"),
    NOT_FOUND_STATION_ID(HttpStatus.NOT_FOUND, "SC40404", "ID가 %s인 기차역을 찾을 수 없습니다"),
    NOT_FOUND_AI_CREATION_ID(HttpStatus.NOT_FOUND, "SC40405", "ID가 %s인 AI 스케줄의 생성 요청을 찾을 수 없습니다"),

    CONFLICT_ALREADY_INSERTED_MATE(HttpStatus.CONFLICT, "SC40902", "이미 내 여행에 추가한 동행 여행입니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
