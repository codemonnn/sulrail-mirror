package com.codemon.sulrail.feature.schedule.application.result;


import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.schedule.domain.Schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public record SearchScheduleResult(
        List<ScheduleResult> scheduleResults,
        Boolean hasNext
) {
    public static SearchScheduleResult of(List<Schedule> schedules, Boolean hasNext, Map<Long, List<String>> scheduleIdToRegionNamesMap) {
        List<ScheduleResult> scheduleResults = schedules.stream()
                .map(schedule -> ScheduleResult.from(schedule, scheduleIdToRegionNamesMap.get(schedule.getId())))
                .toList();
        return new SearchScheduleResult(
                scheduleResults,
                hasNext
        );
    }

    public record ScheduleResult(
            Long id,
            String title,
            LocalDate startDate,
            LocalDate endDate,
            Boolean aiCreated,
            OwnerResult owner,
            List<String> regionNames,
            LocalDateTime createdAt
    ) {
        public static ScheduleResult from(Schedule schedule, List<String> regionNames) {
            return new ScheduleResult(
                    schedule.getId(),
                    schedule.getTitle(),
                    schedule.getStartDate(),
                    schedule.getEndDate(),
                    schedule.getAiCreated(),
                    OwnerResult.from(schedule.getOwner()),
                    regionNames == null ? new ArrayList<>() : regionNames,
                    schedule.getCreatedAt()
            );
        }
    }

    public record OwnerResult(
            Long id,
            String nickname
    ) {
        public static OwnerResult from(Member member) {
            return new OwnerResult(
                    member.getId(),
                    member.getNickname()
            );
        }
    }
}
