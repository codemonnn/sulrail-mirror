package com.codemon.sulrail.feature.place.presentation.response;

import com.codemon.sulrail.feature.place.application.result.SearchReviewResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
            String content,
            Short rating,
            LocalDate startDate,
            List<String> images,
            Boolean isVerified,
            LocalDateTime createdAt,
            Integer likeCount,
            Boolean isLiked,
            Member reviewer
    ) {
        static Review from(SearchReviewResult.ReviewResult review) {
            return new Review(
                    review.id(),
                    review.content(),
                    review.rating(),
                    review.startDate(),
                    review.images(),
                    review.isVerified(),
                    review.createdAt(),
                    review.likeCount(),
                    review.isLiked(),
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
