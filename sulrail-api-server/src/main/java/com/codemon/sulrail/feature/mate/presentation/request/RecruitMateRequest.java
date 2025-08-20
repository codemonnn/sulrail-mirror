package com.codemon.sulrail.feature.mate.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.MateErrorCode;
import com.codemon.sulrail.feature.mate.application.command.RecruitMateCommand;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.domain.MateStyle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RecruitMateRequest(
        @NotBlank(message = "제목은 필수입니다")
        String title,
        @NotBlank(message = "내용은 필수입니다")
        String content,
        @NotNull(message = "여행 시작 일정 ID는 필수입니다")
        Long startPlanId,
        @NotNull(message = "여행 시작 일정 ID는 필수입니다")
        Long endPlanId,
        @Positive(message = "예상 경비는 양수여야 합니다")
        Integer budget,
        Short maximumPeople,
        GenderFilter genderFilter,
        Short minimumAgeFilter,
        Short maximumAgeFilter,
        MateStyle style
) {
    public RecruitMateRequest {
        if (minimumAgeFilter != null && maximumAgeFilter != null && minimumAgeFilter > maximumAgeFilter) {
            throw new SulrailException(MateErrorCode.BAD_REQUEST_AGE_ORDER);
        }
    }

    public RecruitMateCommand toCommand() {
        return RecruitMateCommand.builder()
                .title(title)
                .content(content)
                .startPlanId(startPlanId)
                .endPlanId(endPlanId)
                .budget(budget)
                .genderFilter(genderFilter)
                .minimumAgeFilter(minimumAgeFilter)
                .maximumAgeFilter(maximumAgeFilter)
                .maximumPeople(maximumPeople)
                .mateStyle(style)
                .build();
    }
}
