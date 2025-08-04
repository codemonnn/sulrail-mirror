package com.codemon.sulrail.mate.presentation.request;

import com.codemon.sulrail.mate.application.command.AcceptApplicationCommand;
import jakarta.validation.constraints.NotNull;

public record AcceptApplicationRequest(
        @NotNull(message = "동행에 추가할 사용자의 ID는 필수입니다")
        Long mateId,
        @NotNull(message = "동행 ID는 필수입니다")
        Long mateRecruitmentId
) {
    public AcceptApplicationCommand toCommand() {
        return new AcceptApplicationCommand(mateId, mateRecruitmentId);
    }
}
