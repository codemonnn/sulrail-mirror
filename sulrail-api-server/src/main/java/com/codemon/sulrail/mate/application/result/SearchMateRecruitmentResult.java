package com.codemon.sulrail.mate.application.result;

import com.codemon.sulrail.mate.domain.GenderFilter;
import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.schedule.domain.Plan;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public record SearchMateRecruitmentResult(
        List<MateRecruitmentResult> mateRecruitmentResults,
        Boolean hasNext
) {
    public static SearchMateRecruitmentResult of(
            List<MateRecruitment> mateRecruitments,
            Map<Long, List<String>> scheduleToRegions,
            Boolean hasNext) {
        List<MateRecruitmentResult> mateRecruitmentResults = mateRecruitments.stream()
                .map(mr -> MateRecruitmentResult.of(mr, scheduleToRegions.get(mr.getStartPlan().getSchedule().getId())))
                .toList();

        return new SearchMateRecruitmentResult(mateRecruitmentResults, hasNext);
    }

    public record MateRecruitmentResult(
            Long id,
            String title,
            LocalDateTime startDate,
            LocalDateTime endDate,
            GenderFilter genderFilter,
            Boolean bookmark,
            Boolean isClosed,
            List<String> regionNames
    ) {
        public static MateRecruitmentResult of(MateRecruitment mateRecruitment, List<String> regionNames) {
            return new MateRecruitmentResult(
                    mateRecruitment.getId(),
                    mateRecruitment.getTitle(),
                    LocalDateTime.of(mateRecruitment.getStartPlan().getDate(), getDate(mateRecruitment.getStartPlan())),
                    LocalDateTime.of(mateRecruitment.getEndPlan().getDate(), getDate(mateRecruitment.getEndPlan())),
                    mateRecruitment.getGenderFilter(),
                    false,
                    mateRecruitment.getIsClosed(),
                    regionNames
            );
        }

        private static LocalTime getDate(Plan plan) {
            return plan.getStartTime() == null
                    ? LocalTime.parse("00:00:00")
                    : plan.getStartTime();
        }
    }
}
