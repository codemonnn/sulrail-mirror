package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum MateErrorCode implements ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "MT40000", "잘못된 요청입니다"),
    BAD_REQUEST_PEOPLE(HttpStatus.BAD_REQUEST, "MT40001", "인원 조건은 2명 이상 10명 이하여야 합니다"),
    BAD_REQUEST_AGE(HttpStatus.BAD_REQUEST, "MT40002", "나이 조건은 18세 이상 60세 이하여야 합니다"),
    BAD_REQUEST_AGE_ORDER(HttpStatus.BAD_REQUEST, "MT40003", "최소 나이 조건은 최대 나이 조건보다 작거나 같아야 합니다"),
    BAD_REQUEST_SCHEDULE(HttpStatus.BAD_REQUEST, "MT40004", "한 스케줄의 일정만 공유할 수 있습니다"),
    BAD_REQUEST_BUDGET_ORDER(HttpStatus.BAD_REQUEST, "MT40005", "최소 금액 조건은 최대 금액 조건보다 작거나 같아야 합니다"),
    BAD_REQUEST_DURATION_ORDER(HttpStatus.BAD_REQUEST, "MT40006", "시작 날짜는 종료 날짜보다 빠르거나 같아야 합니다"),

    FORBIDDEN_SCHEDULE(HttpStatus.FORBIDDEN, "MT40301", "본인의 여행에 대해서만 동행을 구할 수 있습니다"),
    FORBIDDEN_APPLY_TO_MINE(HttpStatus.FORBIDDEN, "MT40302", "본인의 동행에는 신청할 수 없습니다"),
    FORBIDDEN_RECRUITMENT_CLOSE(HttpStatus.FORBIDDEN, "MT40303", "구인이 완료된 동행입니다"),
    FORBIDDEN_ALREADY_APPLY(HttpStatus.FORBIDDEN, "MT40304", "이미 신청한 동행 구인입니다"),
    FORBIDDEN_RECRUITMENT_NOT_MINE(HttpStatus.FORBIDDEN, "MT40305", "본인의 동행이 아닙니다"),
    FORBIDDEN_ALREADY_ACCEPT(HttpStatus.FORBIDDEN, "MT40306", "이미 수락한 신청입니다"),
    FORBIDDEN_MATE_RECRUITMENT(HttpStatus.FORBIDDEN, "MT40307", "신청할 수 없는 동행입니다"),
    FORBIDDEN_NOT_GUEST(HttpStatus.FORBIDDEN, "MT40308", "동행의 게스트가 아닙니다"),
    FORBIDDEN_DUPLICATE_REVIEW_ALREADY_EXISTS(HttpStatus.FORBIDDEN, "MT40309", "평가를 완료한 동행자입니다"),
    FORBIDDEN_NOT_PARTICIPANT(HttpStatus.FORBIDDEN, "MT40310", "동행에 참가자가 아닙니다"),
    FORBIDDEN_DONE_MATE_REVIEW(HttpStatus.FORBIDDEN, "MT40311", "이미 리뷰를 완료했습니다"),

    NOT_FOUND_RECRUITMENT_ID(HttpStatus.NOT_FOUND, "MT40402", "ID가 %s인 동행 구인을 찾을 수 없습니다"),
    NOT_FOUND_APPLICATION(HttpStatus.NOT_FOUND, "MT40403", "신청 내역이 없습니다"),

    CONFLICT_SEAT_FULL(HttpStatus.CONFLICT, "MT40901", "동행에 최대 인원을 모두 모집했습니다"),
    CONFLICT_GENDER_FILTER(HttpStatus.CONFLICT, "MT40902", "이미 성별 필터에 적합하지 않은 참가자가 있습니다"),
    CONFLICT_AGE_FILTER(HttpStatus.CONFLICT, "MT40903", "이미 나이 필터에 적합하지 않은 참가자가 있습니다"),
    CONFLICT_LACK_SEAT(HttpStatus.CONFLICT, "MT40904", "이미 참여자가 최대 인원을 초과합니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
