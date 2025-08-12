package com.codemon.sulrail.schedule.application.option;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum TravelTheme {
    CULTURE_HISTORY("문화/역사", List.of(
            new Category("명소", null)
    )),
    NATURE_RELAX("자연/힐링", List.of(
            new Category("명소", null)
    )),
    ACTIVITY_EXPERIENCE("체험/엑티비티", List.of(
            new Category("가게", List.of(
                    "수상/해양 레저업",
                    "수영장",
                    "볼링장",
                    "기타 오락관련 서비스업",
                    "기타 스포츠시설 운영업",
                    "종합 스포츠시설"
            ))
    ));

    private final String keyword;
    private final List<Category> categories;

    public record Category(String first, List<String> seconds) {}
}
