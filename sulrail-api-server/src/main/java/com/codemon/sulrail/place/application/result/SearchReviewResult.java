package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.place.domain.Review;
import org.springframework.data.domain.Slice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record SearchReviewResult(
    List<ReviewResult> reviews,
    Boolean hasNext
) {
    public static SearchReviewResult of(List<ReviewResult> reviews, boolean hasNext) {
        return new SearchReviewResult(reviews, hasNext);
    }

    public record ReviewResult(
            Long id,
            String content,
            Short rating,
            List<String> images,
            LocalDate startDate,
            Boolean isVerified,
            LocalDateTime createdAt,
            Integer likeCount,
            Boolean isLiked,
            MemberResult reviewer
    ) {

        public static ReviewResult of(Review review, List<String> images, boolean isLiked) {
            return new ReviewResult(
                    review.getId(),
                    review.getContent(),
                    review.getRating(),
                    images,
                    review.getSchedule().getStartDate().withDayOfMonth(1),
                    review.getIsVerified(),
                    review.getCreatedAt(),
                    review.getLikeCount(),
                    isLiked,
                    MemberResult.from(review.getSchedule().getOwner())
            );
        }
    }

    public record MemberResult(
            String nickname,
            String profile
    ) {
        public static MemberResult from(Member member) {
            return new MemberResult(member.getNickname(), member.getProfile());
        }
    }
}
