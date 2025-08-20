package com.codemon.sulrail.feature.schedule.presentation.request;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.feature.schedule.application.command.CreateAiScheduleCommand;
import com.codemon.sulrail.feature.schedule.application.option.CompanionType;
import com.codemon.sulrail.feature.schedule.application.option.ScheduleStyle;
import com.codemon.sulrail.feature.schedule.application.option.TravelTheme;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateAiScheduleRequest (
        @NotBlank(message = "스케줄의 제목은 필수입니다")
        String title,
        @NotNull(message = "스케줄의 시작 시간은 필수입니다")
        LocalDate start,
        @NotNull(message = "스케줄의 종료 시간은 필수입니다")
        LocalDate end,
        @NotNull(message = "스케줄의 경로는 필수입니다")
        List<String> codes,
        @NotNull(message = "스케줄의 여행 테마는 필수입니다")
        TravelTheme travelTheme,
        @NotNull(message = "스케줄의 동행자 타입은 필수입니다")
        CompanionType companionType,
        @NotNull(message = "스케줄의 스타일 타입은 필수입니다")
        ScheduleStyle scheduleStyle
) {
    public CreateAiScheduleRequest {
        if (codes.size() < 3) {
            // TODO 커스텀 에러 정의
            throw new SulrailException(ScheduleErrorCode.BAD_REQUEST);
        }
    }

    public CreateAiScheduleCommand toCommand() {
        return new CreateAiScheduleCommand(
                this.title,
                this.start,
                this.end,
                this.codes,
                this.travelTheme,
                this.companionType,
                this.scheduleStyle
        );
    }
}
