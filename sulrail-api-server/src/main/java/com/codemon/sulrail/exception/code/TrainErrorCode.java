package com.codemon.sulrail.exception.code;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@Getter
public enum TrainErrorCode implements ErrorCode {

    BAD_REQUEST(HttpStatus.BAD_REQUEST, "TR40000", "잘못된 요청입니다"),
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "TR40001", "요청 파라미터가 올바르지 않습니다"),
    PAST_DATE_REQUEST(HttpStatus.BAD_REQUEST, "TR40002", "현재 일자보다 이전 날짜/시간의 기차 조회는 불가합니다"),
    EXTERNAL_API_ERROR(HttpStatus.BAD_GATEWAY, "TR50200", "외부 열차 API 연동 중 오류가 발생했습니다"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "TR40300", "접근 권한이 없습니다"),

    NOT_FOUND_PLAN(HttpStatus.NOT_FOUND, "TR40401", "플랜 정보를 찾을 수 없습니다."),
    NOT_FOUND_PLACE(HttpStatus.NOT_FOUND, "TR40402", "장소 정보를 찾을 수 없습니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
