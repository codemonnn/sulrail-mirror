package com.codemon.sulrail.stamp.presentation.request;

import jakarta.validation.constraints.NotNull;

public record CreateStampRequest(
        @NotNull(message = "위도는 필수 입력값입니다.")
        Double latitude,
        @NotNull(message = "경도는 필수 입력값입니다.")
        Double longitude
) {
}
