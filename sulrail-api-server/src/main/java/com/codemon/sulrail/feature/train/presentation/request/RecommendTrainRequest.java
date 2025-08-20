package com.codemon.sulrail.feature.train.presentation.request;

import com.codemon.sulrail.feature.train.application.command.RecommendTrainCommand;
import jakarta.validation.constraints.NotNull;

public record RecommendTrainRequest(
        @NotNull(message = "플랜 id는 필수 입력값입니다.")
        Long planId
) {
    public RecommendTrainCommand toCommand(){
        return new RecommendTrainCommand(planId);
    }
}
