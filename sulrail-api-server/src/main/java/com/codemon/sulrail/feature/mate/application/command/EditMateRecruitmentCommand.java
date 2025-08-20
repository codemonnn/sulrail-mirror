package com.codemon.sulrail.feature.mate.application.command;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.feature.mate.application.constant.MateRecruitmentConstant;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.domain.MateStyle;
import lombok.Builder;

@Builder
public record EditMateRecruitmentCommand(
        Long id,
        String title,
        String content,
        Long startPlanId,
        Long endPlanId,
        Integer budget,
        GenderFilter genderFilter,
        Short maximumPeople,
        Short minimumAgeFilter,
        Short maximumAgeFilter,
        MateStyle style
) {
    public EditMateRecruitmentCommand(Long id, String title, String content,
                                      Long startPlanId, Long endPlanId,
                                      Integer budget, GenderFilter genderFilter, Short maximumPeople, Short minimumAgeFilter, Short maximumAgeFilter, MateStyle style) {
        if (maximumPeople != null && (maximumPeople < MateRecruitmentConstant.PEOPLE_MIN_BOUND || maximumPeople > MateRecruitmentConstant.PEOPLE_MAX_BOUND)) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_PEOPLE);
        }

        if (minimumAgeFilter != null && minimumAgeFilter < MateRecruitmentConstant.AGE_MIN_BOUND) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_AGE);
        }

        if (maximumAgeFilter != null && maximumAgeFilter > MateRecruitmentConstant.AGE_MAX_BOUND) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_AGE);
        }

        this.id = id;
        this.title = title;
        this.content = content;
        this.startPlanId = startPlanId;
        this.endPlanId = endPlanId;
        this.budget = budget;
        this.genderFilter = genderFilter;
        this.maximumPeople = maximumPeople == null ? MateRecruitmentConstant.PEOPLE_MAX_BOUND : maximumPeople;
        this.minimumAgeFilter = minimumAgeFilter == null ? MateRecruitmentConstant.AGE_MIN_BOUND : minimumAgeFilter;
        this.maximumAgeFilter = maximumAgeFilter == null ? MateRecruitmentConstant.AGE_MAX_BOUND : maximumAgeFilter;
        this.style = style;
    }
}
