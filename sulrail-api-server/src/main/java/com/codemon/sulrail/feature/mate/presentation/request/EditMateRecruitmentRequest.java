package com.codemon.sulrail.feature.mate.presentation.request;

import com.codemon.sulrail.feature.mate.application.command.EditMateRecruitmentCommand;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.domain.MateStyle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EditMateRecruitmentRequest(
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
        GenderFilter genderFilter,
        Short maximumPeople,
        Short minimumAgeFilter,
        Short maximumAgeFilter,
        MateStyle style
) {
        public EditMateRecruitmentCommand toCommand(Long id) {
                return EditMateRecruitmentCommand.builder()
                        .id(id)
                        .title(title)
                        .content(content)
                        .startPlanId(startPlanId)
                        .endPlanId(endPlanId)
                        .budget(budget)
                        .genderFilter(genderFilter)
                        .maximumPeople(maximumPeople)
                        .maximumAgeFilter(maximumAgeFilter)
                        .minimumAgeFilter(minimumAgeFilter)
                        .style(style)
                        .build();
        }
}
