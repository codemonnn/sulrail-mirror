package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.place.domain.Review;
import org.springframework.data.domain.Slice;

import java.time.LocalDate;
import java.util.List;

public record SearchReviewResult(
    List<ReviewResult> reviews,
    Boolean hasNext
) {
    public static SearchReviewResult from(Slice<Review> reviews) {
        return new SearchReviewResult(reviews.getContent().stream().map(ReviewResult::from).toList(), reviews.hasNext());
    }

    public record ReviewResult(
            Long id,
            LocalDate startDate,
            Boolean isVerified,
            MemberResult reviewer
    ) {
        public static ReviewResult from(Review review) {
            return new ReviewResult(
                    review.getId(),
                    review.getSchedule().getStartDate().withDayOfMonth(1),
                    review.getIsVerified(),
                    MemberResult.from(review.getReviewer())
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
