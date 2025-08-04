package com.codemon.sulrail.mate.application.command;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.mate.domain.GenderFilter;
import com.codemon.sulrail.mate.domain.MateStyle;
import lombok.Builder;

@Builder
public record RecruitMateCommand(
        String title,
        String content,
        Long startPlanId,
        Long endPlanId,
        Integer budget,
        Short maximumPeople,
        GenderFilter genderFilter,
        Short minimumAgeFilter,
        Short maximumAgeFilter,
        MateStyle mateStyle
) {
    static final Short PEOPLE_MIN_BOUND = 2;
    static final Short PEOPLE_MAX_BOUND = 10;
    static final Short AGE_MIN_BOUND = 18;
    static final Short AGE_MAX_BOUND = 60;

    public RecruitMateCommand(String title, String content, Long startPlanId, Long endPlanId, Integer budget, Short maximumPeople, GenderFilter genderFilter, Short minimumAgeFilter, Short maximumAgeFilter, MateStyle mateStyle) {
        if (maximumPeople != null && (maximumPeople < PEOPLE_MIN_BOUND || maximumPeople > PEOPLE_MAX_BOUND)) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_PEOPLE);
        }

        if (minimumAgeFilter != null && minimumAgeFilter < AGE_MIN_BOUND) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_AGE);
        }

        if (maximumAgeFilter != null && maximumAgeFilter > AGE_MAX_BOUND) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_AGE);
        }

        this.title = title;
        this.content = content;
        this.startPlanId = startPlanId;
        this.endPlanId = endPlanId;
        this.budget = budget;
        this.maximumPeople = maximumPeople == null ? PEOPLE_MAX_BOUND : maximumPeople;
        this.genderFilter = genderFilter;
        this.minimumAgeFilter = minimumAgeFilter == null ? AGE_MIN_BOUND : minimumAgeFilter;
        this.maximumAgeFilter = maximumAgeFilter == null ? AGE_MAX_BOUND : maximumAgeFilter;
        this.mateStyle = mateStyle;
    }
}
