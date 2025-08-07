package com.codemon.sulrail.place.presentation.response;

import com.codemon.sulrail.place.application.result.SearchReviewResult;

import java.time.LocalDate;
import java.util.List;

public record SearchReviewResponse(
        Boolean success,
        Boolean hasNext,
        List<Review> reviews
) {
    public static SearchReviewResponse from(SearchReviewResult result) {
        return new SearchReviewResponse(true, result.hasNext(), result.reviews().stream().map(Review::from).toList());
    }

    record Review(
            Long id,
            LocalDate startDate,
            Boolean isVerified,
            Member reviewer
    ) {
        static Review from(SearchReviewResult.ReviewResult review) {
            return new Review(
                    review.id(),
                    review.startDate(),
                    review.isVerified(),
                    Member.from(review.reviewer())
            );
        }
    }

    record Member(
            String nickname,
            String profile
    ) {
        static Member from(SearchReviewResult.MemberResult result) {
            return new Member(result.nickname(), result.profile());
        }
    }
}
