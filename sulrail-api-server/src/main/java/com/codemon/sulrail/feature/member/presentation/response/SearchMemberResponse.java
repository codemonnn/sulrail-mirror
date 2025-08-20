package com.codemon.sulrail.feature.member.presentation.response;

import com.codemon.sulrail.feature.member.application.result.SearchMemberResult;

import java.time.LocalDate;
import java.util.List;

public record SearchMemberResponse(
        Boolean	success,
        String username,
        String phone,
        String profile,
        String nickname,
        String gender,
        LocalDate birthDate,
        String introduction,
        String mbti,
        Integer sulrailSpeed,
        List<MateReview> mateReviews
) {
    public record MateReview(
            Short rating,
            String content
    ) {
        public static MateReview from(SearchMemberResult.MateReviewResult result) {
            return new MateReview(result.rating(), result.content());
        }
    }

    public static SearchMemberResponse from(SearchMemberResult result) {
        return new SearchMemberResponse(
                true,
                result.username(),
                result.phone(),
                result.profile(),
                result.nickname(),
                result.gender().name(),
                result.birthDate(),
                result.introduction(),
                result.mbti(),
                result.sulrailSpeed().intValue(),
                result.mateReviews().stream().map(MateReview::from).toList()
        );
    }
}


