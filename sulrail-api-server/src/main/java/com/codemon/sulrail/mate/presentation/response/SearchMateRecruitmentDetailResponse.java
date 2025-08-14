package com.codemon.sulrail.mate.presentation.response;

import com.codemon.sulrail.mate.application.result.SearchMateRecruitmentDetailResult;
import com.codemon.sulrail.mate.application.result.SearchMateRecruitmentDetailResult.MemberResult;
import com.codemon.sulrail.mate.domain.GenderFilter;
import com.codemon.sulrail.mate.domain.MateStyle;

import java.time.LocalDateTime;
import java.util.List;

public record SearchMateRecruitmentDetailResponse(
        Boolean success,
        Long id,
        String title,
        String content,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Short maxPeople,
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
        Member host,
        List<Member> guests,
        List<String> regionNames
) {
    public static SearchMateRecruitmentDetailResponse from(SearchMateRecruitmentDetailResult result) {
        return new SearchMateRecruitmentDetailResponse(
                true,
                result.id(),
                result.title(),
                result.content(),
                result.startDate(),
                result.endDate(),
                result.maximumPeople(),
                result.genderFilter(),
                result.minimumAgeFilter(),
                result.maximumAgeFilter(),
                result.budget(),
                result.mateStyle(),
                result.image(),
                result.isClosed(),
                result.createdAt(),
                result.updatedAt(),
                result.bookmark(),
                result.isApplied(),
                Member.from(result.host()),
                result.guests().stream().map(Member::from).toList(),
                result.regionNames()
        );
    }

    public record Member(
            Long id,
            String profile,
            String nickname
    ) {
        public static Member from(MemberResult result) {
            return new Member(result.id(), result.profile(), result.nickname());
        }
    }
}
