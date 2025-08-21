package com.codemon.sulrail.feature.mate.application.option;

import com.codemon.sulrail.feature.mate.domain.QMateRecruitment;
import com.querydsl.core.types.OrderSpecifier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum MateRecruitmentSort {
    DEADLINE_ASC("DEADLINE", true, QMateRecruitment.mateRecruitment.startPlan.date.asc()),
    DEADLINE_DESC("DEADLINE", false, QMateRecruitment.mateRecruitment.startPlan.date.desc()),
    LEFT_SEAT_ASC("LEFT_SEAT", true, QMateRecruitment.mateRecruitment.leftSeat.asc()),
    LEFT_SEAT_DESC("LEFT_SEAT", false, QMateRecruitment.mateRecruitment.leftSeat.desc());


    private final String field;
    private final Boolean isAsc;
    private final OrderSpecifier<?> order;
}
