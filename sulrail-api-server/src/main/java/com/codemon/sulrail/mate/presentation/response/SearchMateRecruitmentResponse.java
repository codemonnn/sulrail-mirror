package com.codemon.sulrail.mate.presentation.response;

import com.codemon.sulrail.mate.application.result.SearchMateRecruitmentResult;
import com.codemon.sulrail.mate.domain.GenderFilter;
import com.codemon.sulrail.mate.application.result.SearchMateRecruitmentResult.MateRecruitmentResult;

import java.time.LocalDateTime;
import java.util.List;

public record SearchMateRecruitmentResponse(
        Boolean success,
        Boolean hasNext,
        List<MateRecruitment> mateRecruitments
) {
    public static SearchMateRecruitmentResponse from(SearchMateRecruitmentResult result) {
        List<MateRecruitment> mateRecruitments = result.mateRecruitmentResults().stream()
                .map(MateRecruitment::from)
                .toList();

        return new SearchMateRecruitmentResponse(true, result.hasNext(), mateRecruitments);
    }

    public record MateRecruitment(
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
        public static MateRecruitment from(MateRecruitmentResult result) {
            return new MateRecruitment(
                    result.id(),
                    result.title(),
                    result.startDate(),
                    result.endDate(),
                    result.genderFilter(),
                    result.bookmark(),
                    result.isClosed(),
                    result.maxPeople(),
                    result.leftSeat(),
                    result.image(),
                    result.createdAt(),
                    result.regionNames());
        }
    }
}
