package com.codemon.sulrail.schedule.application.command;

public record CreateCustomPlanCommand(
        Long scheduleId,
        java.time.@jakarta.validation.constraints.NotNull(message = "커스텀 일자는 필수입니다") LocalDateTime date,
        String title,
        String content,
        String address,
        Double latitude,
        Double longitude
) {
}
