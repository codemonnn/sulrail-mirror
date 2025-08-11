package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum AuthErrorCode implements ErrorCode {
    BAD_REQUEST(HttpStatus.BAD_REQUEST, "AU40000", "잘못된 요청입니다"),
    BAD_REQUEST_JWT(HttpStatus.BAD_REQUEST, "AU40001", "유효하지 않은 토큰입니다"),
    BAD_REQUEST_VERIFICATION(HttpStatus.BAD_REQUEST, "AU40001", "인증 정보가 유효하지 않습니다"),
    BAD_REQUEST_NOT_FOUND_REFRESH(HttpStatus.BAD_REQUEST, "AU40003", "Refresh token이 누락되었습니다"),
    BAD_REQUEST_INVALID_REFRESH(HttpStatus.BAD_REQUEST, "AU40004", "Refresh token이 유효하지 않습니다"),

    UNAUTHORIZED_USER(HttpStatus.UNAUTHORIZED, "AU40100", "로그인이 필요합니다"),
    UNAUTHORIZED_USER_PRINCIPAL(HttpStatus.UNAUTHORIZED, "AU40101", "현재 로그인 한 사용자를 찾을 수 없습니다"),
    UNAUTHORIZED_EXPIRED_TOKEN(HttpStatus.UNAUTHORIZED, "AU40102", "토큰이 만료되었습니다"),
    UNAUTHORIZED_INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AU40103", "토큰이 유효하지 않습니다"),

    FORBIDDEN(HttpStatus.FORBIDDEN, "AU40300", "권한이 없습니다"),

    NOT_FOUND_VERIFICATION(HttpStatus.NOT_FOUND, "AU40401", "전화번호 인증 내역을 찾을 수 없습니다"),

    ALREADY_EXISTS(HttpStatus.CONFLICT, "AU40900", "이미 존재하는 사용자입니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
