package com.codemon.sulrail.feature.schedule.application.option;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum CompanionType {
    FRIEND("친구"),
    COUPLE("연인"),
    FAMILY("가족"),
    COLLEAGUE("동료"),
    SOLO("혼자");

    private final String keyword;
}
