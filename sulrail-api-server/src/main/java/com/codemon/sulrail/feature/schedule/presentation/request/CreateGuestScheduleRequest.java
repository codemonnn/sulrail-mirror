package com.codemon.sulrail.feature.schedule.presentation.request;

import jakarta.validation.constraints.NotNull;

public record CreateGuestScheduleRequest(
        @NotNull(message = "동행 ID는 필수입니다")
        Long mateRecruitmentId
) {
}
