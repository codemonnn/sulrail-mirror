package com.codemon.sulrail.mate.application.result;

import com.codemon.sulrail.mate.domain.GenderFilter;
import com.codemon.sulrail.mate.domain.MateRecruitment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SearchMateRecruitmentResult(
        List<MateRecruitmentResult> mateRecruitmentResults,
        Boolean hasNext
) {
    public static SearchMateRecruitmentResult of(List<MateRecruitment> mateRecruitments, Boolean hasNext) {
        List<MateRecruitmentResult> mateRecruitmentResults = mateRecruitments.stream()
                .map(MateRecruitmentResult::from)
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
            Boolean isClosed
    ) {
        public static MateRecruitmentResult from(MateRecruitment mateRecruitment) {
            return new MateRecruitmentResult(
                    mateRecruitment.getId(),
                    mateRecruitment.getTitle(),
                    LocalDateTime.of(mateRecruitment.getStartPlan().getDate(), mateRecruitment.getStartPlan().getStartTime()),
                    LocalDateTime.of(mateRecruitment.getEndPlan().getDate(), mateRecruitment.getEndPlan().getStartTime()),
                    mateRecruitment.getGenderFilter(),
                    false,
                    mateRecruitment.getIsClosed()
            );
        }
    }
}
