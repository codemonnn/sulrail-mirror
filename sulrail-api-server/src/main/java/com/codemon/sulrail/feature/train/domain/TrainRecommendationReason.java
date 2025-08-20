package com.codemon.sulrail.feature.train.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TrainRecommendationReason {
    FASTEST("가장 빠르게 도착하는 열차입니다."),
    NEAREST_DEPART("선택한 일정에서 가장 가까운 출발역에서 탑승 가능합니다."),
    NEAREST_ARRIVE("선택한 일정 다음 일정에 가장 가까운 역으로 도착합니다."),
    USE_NEARBY_DEPART("가까운 역에 편성이 없어 인근 역을 추천합니다."),
    DEFAULT_FAST("다음 일정 시작 전에 도착 가능한 편성입니다.");

    private final String message;
}
