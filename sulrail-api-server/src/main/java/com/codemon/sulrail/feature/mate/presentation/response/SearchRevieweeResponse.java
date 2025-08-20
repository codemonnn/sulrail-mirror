package com.codemon.sulrail.feature.mate.presentation.response;

import com.codemon.sulrail.feature.mate.application.result.SearchRevieweeResult;

import java.util.List;

public record SearchRevieweeResponse(
        Boolean success,
        List<Member> reviewees
) {
    public static SearchRevieweeResponse from(SearchRevieweeResult result) {
        return new SearchRevieweeResponse(
                true,
                result.reviewees().stream().map(Member::from).toList()
        );
    }

    record Member(
            Long id,
            String nickname,
            String profile
    ) {
        public static Member from(SearchRevieweeResult.MemberResult result) {
            return new Member(
                    result.id(),
                    result.nickname(),
                    result.profile()
            );
        }
    }
}
