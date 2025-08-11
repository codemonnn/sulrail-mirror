package com.codemon.sulrail.security.application.dto;

import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.ErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum JwtStatus {
    VALID(null),
    EXPIRED(AuthErrorCode.UNAUTHORIZED_EXPIRED_TOKEN),
    INVALID(AuthErrorCode.UNAUTHORIZED_INVALID_TOKEN);

    private final ErrorCode errorCode;
}
