package com.codemon.sulrail.feature.place.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OcrFailReason {
    NO_RECEIPT("파일이 없습니다."),
    MISMATCH("영수증 상호명과 방문한 플레이스명이 일치하지 않습니다."),
    OCR_ERROR("OCR이 호출/응답하지 않았습니다."),
    TIMEOUT("지정 시간이 초과되었습니다.");

    private final String message;
}
