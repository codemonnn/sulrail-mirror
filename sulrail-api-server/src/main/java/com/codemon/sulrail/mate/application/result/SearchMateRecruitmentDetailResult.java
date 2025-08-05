package com.codemon.sulrail.mate.application.result;

import com.codemon.sulrail.mate.domain.GenderFilter;
import com.codemon.sulrail.mate.domain.MateRecruitment;
import com.codemon.sulrail.mate.domain.MateStyle;
import com.codemon.sulrail.member.domain.Member;

import java.time.LocalDateTime;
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
                LocalDateTime.of(mateRecruitment.getStartPlan().getDate(), mateRecruitment.getStartPlan().getStartTime()),
                LocalDateTime.of(mateRecruitment.getEndPlan().getDate(), mateRecruitment.getEndPlan().getStartTime()),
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
