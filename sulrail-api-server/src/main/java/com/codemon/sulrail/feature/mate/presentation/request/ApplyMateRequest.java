package com.codemon.sulrail.feature.mate.presentation.request;

import jakarta.validation.constraints.NotNull;

public record ApplyMateRequest(
        @NotNull(message = "신청할 동행의 ID는 필수입니다")
        Long mateRecruitmentId
) {
}
