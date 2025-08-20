package com.codemon.sulrail.feature.schedule.presentation.response;

import com.codemon.sulrail.feature.schedule.application.result.SearchScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchScheduleResult.ScheduleResult;
import com.codemon.sulrail.feature.schedule.application.result.SearchScheduleResult.OwnerResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SearchScheduleResponse(
        Boolean success,
        Boolean hasNext,
        List<Schedule> schedules
) {
    public static SearchScheduleResponse from(SearchScheduleResult result) {
        List<Schedule> schedules = result.scheduleResults().stream()
                .map(Schedule::from)
                .toList();
        return new SearchScheduleResponse(true, result.hasNext(), schedules);
    }

    public record Schedule(
            Long id,
            String title,
            LocalDate startDate,
            LocalDate endDate,
            Boolean aiCreated,
            Owner owner,
            List<String> regionNames,
            LocalDateTime createdAt
    ) {
        public static Schedule from(ScheduleResult result) {
            return new Schedule(
                    result.id(),
                    result.title(),
                    result.startDate(),
                    result.endDate(),
                    result.aiCreated(),
                    Owner.from(result.owner()),
                    result.regionNames(),
                    result.createdAt()
            );
        }
    }

    public record Owner(
            Long id,
            String nickname
    ) {
        public static Owner from(OwnerResult result) {
            return new Owner(
                    result.id(),
                    result.nickname()
            );
        }
    }
}
