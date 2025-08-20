package com.codemon.sulrail.feature.stamp.presentation.request;

import com.codemon.sulrail.feature.stamp.application.command.CreateStampCommand;
import jakarta.validation.constraints.NotNull;

public record CreateStampRequest(
        @NotNull(message = "위도는 필수 입력값입니다.")
        Double latitude,
        @NotNull(message = "경도는 필수 입력값입니다.")
        Double longitude
) {
        public CreateStampCommand toCommand() {
                return new CreateStampCommand(latitude, longitude);
        }
}
