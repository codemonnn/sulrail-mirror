package com.codemon.sulrail.mate.application.result;

import com.codemon.sulrail.mate.domain.GenderFilter;
import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.mate.persistence.po.MateRecruitmentPo;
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
            List<MateRecruitmentPo> pos,
            Map<Long, List<String>> scheduleToRegions,
            Boolean hasNext) {
        List<MateRecruitmentResult> mateRecruitmentResults = pos.stream()
                .map(po -> MateRecruitmentResult.of(po, scheduleToRegions.get(po.mateRecruitment().getStartPlan().getSchedule().getId())))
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
            Short maxPeople,
            Short leftSeat,
            String image,
            LocalDateTime createdAt,
            List<String> regionNames
    ) {
        public static MateRecruitmentResult of(MateRecruitmentPo po, List<String> regionNames) {
            return new MateRecruitmentResult(
                    po.mateRecruitment().getId(),
                    po.mateRecruitment().getTitle(),
                    LocalDateTime.of(po.mateRecruitment().getStartPlan().getDate(), getDate(po.mateRecruitment().getStartPlan())),
                    LocalDateTime.of(po.mateRecruitment().getEndPlan().getDate(), getDate(po.mateRecruitment().getEndPlan())),
                    po.mateRecruitment().getGenderFilter(),
                    po.isBookmarked(),
                    po.mateRecruitment().getIsClosed(),
                    po.mateRecruitment().getMaximumPeople(),
                    po.mateRecruitment().getLeftSeat(),
                    po.mateRecruitment().getImage(),
                    po.mateRecruitment().getCreatedAt(),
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
