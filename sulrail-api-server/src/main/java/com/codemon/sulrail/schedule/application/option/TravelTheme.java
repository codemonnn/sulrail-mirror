package com.codemon.sulrail.schedule.application.option;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum TravelTheme {
    CULTURE_HISTORY("문화/역사", List.of(
    )),
    NATURE_RELAX("자연/힐링", List.of(
    )),
    ACTIVITY_EXPERIENCE("체험/엑티비티", List.of(
    ));

    private final String keyword;
    private final List<Category> categories;

    public record Category(String first, List<String> seconds) {}
}
