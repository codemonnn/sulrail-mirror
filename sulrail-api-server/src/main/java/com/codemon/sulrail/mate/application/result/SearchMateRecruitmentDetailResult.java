package com.codemon.sulrail.mate.application.result;

import com.codemon.sulrail.mate.domain.GenderFilter;
import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.mate.domain.MateStyle;
import com.codemon.sulrail.member.domain.Member;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SearchMateRecruitmentDetailResult(
        Long id,
        String title,
        String content,
        LocalDate startDate,
        LocalDate endDate,
        Short maximumPeople,
        GenderFilter genderFilter,
        Short minimumAgeFilter,
        Short maximumAgeFilter,
        Integer budget,
        MateStyle mateStyle,
        Boolean isClosed,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Boolean bookmark,
        MemberResult host,
        List<MemberResult> guests
) {
    public static SearchMateRecruitmentDetailResult of(MateRecruitment mateRecruitment, Member host, List<Member> guests) {
        List<MemberResult> guestResults = guests.stream()
                .map(MemberResult::from)
                .toList();

        return new SearchMateRecruitmentDetailResult(
                mateRecruitment.getId(),
                mateRecruitment.getTitle(),
                mateRecruitment.getContent(),
                mateRecruitment.getStartPlan().getDate(),
                mateRecruitment.getEndPlan().getDate(),
                mateRecruitment.getMaximumPeople(),
                mateRecruitment.getGenderFilter(),
                mateRecruitment.getMinimumAgeFilter(),
                mateRecruitment.getMaximumAgeFilter(),
                mateRecruitment.getBudget(),
                mateRecruitment.getStyle(),
                mateRecruitment.getIsClosed(),
                mateRecruitment.getCreatedAt(),
                mateRecruitment.getUpdatedAt(),
                false,
                MemberResult.from(host),
                guestResults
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
