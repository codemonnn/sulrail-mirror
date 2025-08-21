package com.codemon.sulrail.feature.schedule.application.option;

import com.codemon.sulrail.feature.schedule.domain.QSchedule;
import com.querydsl.core.types.OrderSpecifier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ScheduleSort {
    END_DATE_ASC("end_date", true, QSchedule.schedule.endDate.asc()),
    END_DATE_DESC("end_date", false, QSchedule.schedule.endDate.desc());

    private final String field;
    private final Boolean isAsc;
    private final OrderSpecifier<?> order;
}
