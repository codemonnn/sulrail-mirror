package com.codemon.sulrail.schedule.application.result;


import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.schedule.domain.Schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public record SearchScheduleResult(
        List<ScheduleResult> scheduleResults,
        Boolean hasNext
) {
    public static SearchScheduleResult of(List<Schedule> schedules, Boolean hasNext, Map<Long, List<String>> scheduleIdToSdNamesMap) {
        List<ScheduleResult> scheduleResults = schedules.stream()
                .map(schedule -> ScheduleResult.from(schedule, scheduleIdToSdNamesMap.get(schedule.getId())))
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
            List<String> sdNames,
            LocalDateTime createdAt
    ) {
        public static ScheduleResult from(Schedule schedule, List<String> sdNames) {
            return new ScheduleResult(
                    schedule.getId(),
                    schedule.getTitle(),
                    schedule.getStartDate(),
                    schedule.getEndDate(),
                    schedule.getAiCreated(),
                    OwnerResult.from(schedule.getOwner()),
                    sdNames == null ? new ArrayList<>() : sdNames,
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
