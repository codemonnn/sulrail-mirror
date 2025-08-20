package com.codemon.sulrail.feature.mate.application.result;

import com.codemon.sulrail.feature.mate.domain.GenderFilter;
import com.codemon.sulrail.feature.mate.domain.MateRecruitment;
import com.codemon.sulrail.feature.mate.domain.MateStyle;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.schedule.domain.Plan;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public record SearchMateRecruitmentDetailResult(
        Long id,
        String title,
        String content,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Short maximumPeople,
        GenderFilter genderFilter,
        Short minimumAgeFilter,
        Short maximumAgeFilter,
        Integer budget,
        MateStyle mateStyle,
        String image,
        Boolean isClosed,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Boolean bookmark,
        Boolean isApplied,
        MemberResult host,
        List<MemberResult> guests,
        List<String> regionNames
) {
    private static LocalTime getTime(Plan plan) {
        return plan.getStartTime() == null
                ? LocalTime.parse("00:00:00")
                : plan.getStartTime();
    }

    public static SearchMateRecruitmentDetailResult of(
            MateRecruitment mateRecruitment,
            Boolean isBookmarked,
            Boolean isApplied,
            Member host,
            List<Member> guests,
            List<String> regionNames) {
        List<MemberResult> guestResults = guests.stream()
                .map(MemberResult::from)
                .toList();

        return new SearchMateRecruitmentDetailResult(
                mateRecruitment.getId(),
                mateRecruitment.getTitle(),
                mateRecruitment.getContent(),
                LocalDateTime.of(mateRecruitment.getStartPlan().getDate(), getTime(mateRecruitment.getStartPlan())),
                LocalDateTime.of(mateRecruitment.getEndPlan().getDate(), getTime(mateRecruitment.getEndPlan())),
                mateRecruitment.getMaximumPeople(),
                mateRecruitment.getGenderFilter(),
                mateRecruitment.getMinimumAgeFilter(),
                mateRecruitment.getMaximumAgeFilter(),
                mateRecruitment.getBudget(),
                mateRecruitment.getStyle(),
                mateRecruitment.getImage(),
                mateRecruitment.getIsClosed(),
                mateRecruitment.getCreatedAt(),
                mateRecruitment.getUpdatedAt(),
                isBookmarked,
                isApplied,
                MemberResult.from(host),
                guestResults,
                regionNames
        );
    }

    public record MemberResult(
            Long id,
            String nickname,
            String profile
    ) {
        public static MemberResult from(Member member) {
            return new MemberResult(member.getId(), member.getNickname(), member.getProfile());
        }
    }
}
