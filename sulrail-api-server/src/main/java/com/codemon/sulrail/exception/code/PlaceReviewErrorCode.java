package com.codemon.sulrail.exception.code;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum PlaceReviewErrorCode implements ErrorCode {
    BAD_REQUEST_TOO_MANY_IMAGES(HttpStatus.BAD_REQUEST, "PR40004", "이미지는 최대 5개까지 등록할 수 있습니다.");


    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
