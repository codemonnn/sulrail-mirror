package com.codemon.sulrail.exception.code;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum PlaceErrorCode implements ErrorCode {

    BAD_REQUEST(HttpStatus.BAD_REQUEST, "PL40000", "잘못된 요청입니다"),
    BAD_REQUEST_EMPTY_KEYWORD(HttpStatus.BAD_REQUEST, "PL40001", "검색어는 필수입니다"),
    BAD_REQUEST_INVALID_CATEGORY(HttpStatus.BAD_REQUEST, "PL40003", "존재하지 않는 카테고리입니다"),
    BAD_REQUEST_TOO_MANY_IMAGES(HttpStatus.BAD_REQUEST, "PL40004", "이미지는 최대 5개까지 등록할 수 있습니다."),

    NOT_FOUND_PLACE_ID(HttpStatus.NOT_FOUND, "PL40401", "ID가 %s인 플레이스를 찾을 수 없습니다"),
    NOT_FOUND_SEARCH_RESULT(HttpStatus.NOT_FOUND, "PL40402", "검색 조건에 맞는 플레이스를 찾을 수 없습니다"),

    // ------Review
    CANNOT_RECOMMEND_OWN_REVIEW(HttpStatus.BAD_REQUEST, "RV40001", "본인 리뷰는 추천할 수 없습니다."),

    NOT_FOUND_REVIEW_ID(HttpStatus.NOT_FOUND, "RV40401", "ID가 %s인 리뷰를 찾을 수 없습니다.");


    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
