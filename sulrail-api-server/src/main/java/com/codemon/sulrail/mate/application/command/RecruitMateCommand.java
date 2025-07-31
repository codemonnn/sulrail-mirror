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
    static final Integer PEOPLE_MIN_BOUND = 2;
    static final Integer PEOPLE_MAX_BOUND = 10;
    static final Integer AGE_MIN_BOUND = 18;
    static final Integer AGE_MAX_BOUND = 60;

    public RecruitMateCommand {
        if (maximumPeople != null && (maximumPeople < PEOPLE_MIN_BOUND || maximumPeople > PEOPLE_MAX_BOUND)) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_PEOPLE);
        }

        if (minimumAgeFilter < AGE_MIN_BOUND || maximumAgeFilter > AGE_MAX_BOUND) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_AGE);
        }
    }
}
