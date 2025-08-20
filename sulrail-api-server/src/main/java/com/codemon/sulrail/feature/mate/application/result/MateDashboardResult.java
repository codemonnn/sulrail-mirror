package com.codemon.sulrail.feature.mate.application.result;

import com.codemon.sulrail.feature.mate.persistence.po.MateRecruitmentPo;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;

import java.time.LocalDate;
import java.util.List;

public record MateDashboardResult(
        Integer totalGuestCount,
        Integer totalHostCount,
        Integer applicationCount,
        List<MateRecruitmentResult> closestDeadlineMates,
        List<MateRecruitmentResult> closestPostedMates
) {
    public static MateDashboardResult of(Integer totalGuestCount, Integer totalHostCount, Integer applicationCount, List<MateRecruitmentPo> closestDeadlines, List<MateRecruitmentPo> closestPosted) {
        return new MateDashboardResult(
                totalGuestCount,
                totalHostCount,
                applicationCount,
                closestDeadlines.stream().map(MateRecruitmentResult::from).toList(),
                closestPosted.stream().map(MateRecruitmentResult::from).toList());
    }

    public record MateRecruitmentResult(
            Long id,
            String title,
            LocalDate startDate,
            LocalDate endDate,
            Short maxPeople,
            Short leftSeat,
            GenderFilter genderFilter,
            String image,
            Boolean bookmark
    ) {
        public static MateRecruitmentResult from(MateRecruitmentPo po) {
            return new MateRecruitmentResult(
                    po.mateRecruitment().getId(),
                    po.mateRecruitment().getTitle(),
                    po.mateRecruitment().getStartPlan().getDate(),
                    po.mateRecruitment().getEndPlan().getDate(),
                    po.mateRecruitment().getMaximumPeople(),
                    po.mateRecruitment().getLeftSeat(),
                    po.mateRecruitment().getGenderFilter(),
                    po.mateRecruitment().getImage(),
                    po.isBookmarked()
            );
        }
    }
}
