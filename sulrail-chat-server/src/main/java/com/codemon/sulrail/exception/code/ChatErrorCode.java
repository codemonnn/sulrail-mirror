package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ChatErrorCode implements ErrorCode {
    FORBIDDEN_NOT_PARTICIPANT(HttpStatus.FORBIDDEN, "CH40302", "본인이 참여하는 채팅방만 접근할 수 있습니다"),

    NOT_FOUND_ROOM_ID(HttpStatus.NOT_FOUND, "CH40402", "ID가 %s인 채팅방을 찾을 수 없습니다"),
    NOT_FOUND_PARTICIPANT(HttpStatus.NOT_FOUND, "CH40403", "ID가 %s인 채팅방에 참여하고 있지 않습니다"),

    CONFLICT_ALREADY_JOIN(HttpStatus.CONFLICT, "CH40902", "이미 참여하고 있는 채팅방입니다"),
    CONFLICT_ALREADY_LEFT(HttpStatus.CONFLICT, "CH40903", "이미 나간 채팅방입니다");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
