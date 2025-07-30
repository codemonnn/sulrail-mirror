package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum MemberErrorCode implements ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "MB40000", "잘못된 요청입니다"),
    BAD_REQUEST_IDEMPOTENT_KEY(HttpStatus.BAD_REQUEST, "MB40001", "멱등키가 올바르지 않습니다"),
    BAD_REQUEST_MIN_AGE(HttpStatus.BAD_REQUEST, "MB40002", "만 18세 이하는 가입할 수 없습니다"),

    FORBIDDEN(HttpStatus.FORBIDDEN, "MB40300", "권한이 없습니다"),

    NOT_FOUND(HttpStatus.NOT_FOUND, "MB40400", "사용자를 찾을 수 없습니다"),
    NOT_FOUND_MEMBER_ID(HttpStatus.NOT_FOUND, "MB40400", "ID가 %s인 사용자를 찾을 수 없습니다"),
    NOT_FOUND_MEMBER_USERNAME(HttpStatus.NOT_FOUND, "MB40400", "유저네임이 %s인 사용자를 찾을 수 없습니다"),
    NOT_FOUND_VERIFICATION(HttpStatus.NOT_FOUND, "MB40401", "전화번호 인증 내역을 찾을 수 없습니다"),

    ALREADY_EXISTS(HttpStatus.CONFLICT, "MB40900", "이미 존재하는 사용자입니다"),
    ALREADY_EXISTS_USERNAME(HttpStatus.CONFLICT, "MB40901", "유저네임 %s을/를 이미 사용 중입니다"),
    ALREADY_EXISTS_NICKNAME(HttpStatus.CONFLICT, "MB40902", "닉네임 %s을/를 이미 사용 중입니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
