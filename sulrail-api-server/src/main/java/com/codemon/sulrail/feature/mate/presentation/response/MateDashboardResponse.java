package com.codemon.sulrail.feature.mate.presentation.response;

import com.codemon.sulrail.feature.mate.application.result.MateDashboardResult;
import com.codemon.sulrail.feature.mate.domain.GenderFilter;

import java.time.LocalDate;
import java.util.List;

public record MateDashboardResponse(
        Boolean success,
        Integer totalGuestCount,
        Integer totalHostCount,
        Integer applyChatCount,
        List<MateRecruitment> closestDeadlineMates,
        List<MateRecruitment> closestPostedMates
) {
    public static MateDashboardResponse from(MateDashboardResult result) {
        return new MateDashboardResponse(
                true,
                result.totalGuestCount(),
                result.totalHostCount(),
                result.applicationCount(),
                result.closestDeadlineMates().stream().map(MateRecruitment::from).toList(),
                result.closestDeadlineMates().stream().map(MateRecruitment::from).toList()
        );
    }

    public record MateRecruitment(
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
        static MateRecruitment from(MateDashboardResult.MateRecruitmentResult result) {
            return new MateRecruitment(
                    result.id(),
                    result.title(),
                    result.startDate(),
                    result.endDate(),
                    result.maxPeople(),
                    result.leftSeat(),
                    result.genderFilter(),
                    result.image(),
                    result.bookmark()
            );
        }
    }
}
