package com.codemon.sulrail.feature.schedule.application.option;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum TravelTheme {
    CULTURE_HISTORY("문화/역사", List.of(
            new Category("명소", List.of(
                    "궁궐/종묘",
                    "유적지",
                    "지역축제",
                    "천연기념물",
                    "고택/생가/민속마을",
                    "비/탑/문/각",
                    "왕릉/고분",
                    "서원/향교/서당",
                    "유원지",
                    "성터",
                    "국보"
            ))
    )),
    NATURE_RELAX("자연/힐링", List.of(
            new Category("명소", List.of(
                    "폭포/계곡",
                    "관광농원",
                    "아쿠아리움",
                    "테마공원",
                    "식물원",
                    "온천",
                    "휴양림/수목원",
                    "먹거리/패션거리",
                    "동물원"
            ))
    )),
    PHOTO_SPOT("포토스팟", List.of(
            new Category("명소", List.of(
                    "아쿠아리움",
                    "일반관광지",
                    "유명관광지",
                    "드라마/영화촬영지"
            ))
    )),
    WITH_ALCOHOL("전통주문화", List.of(
            new Category("가게", List.of(
                    "주류 소매업"
            )),
            new Category("음식점", List.of(
                    "요리 주점",
                    "생맥주 전문"
            ))
    )),
    ACTIVITY_EXPERIENCE("체험/엑티비티", List.of(
            new Category("가게", List.of(
                    "수상/해양 레저업",
                    "수영장",
                    "볼링장",
                    "기타 오락관련 서비스업",
                    "기타 스포츠시설 운영업",
                    "종합 스포츠시설"
            )),
            new Category("명소", List.of(
                    "일반관광지",
                    "테마공원"
            ))
    ));

    private final String keyword;
    private final List<Category> categories;

    public record Category(String first, List<String> seconds) {}
}
