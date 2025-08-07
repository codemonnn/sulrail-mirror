package com.codemon.sulrail.place.application;

import com.codemon.sulrail.place.application.result.SearchReviewResult;
import com.codemon.sulrail.place.application.command.SearchReviewCommand;
import com.codemon.sulrail.place.domain.Review;
import com.codemon.sulrail.place.persistence.ReviewQueryRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewService {
    private final ReviewQueryRepository reviewQueryRepository;

    @Transactional(readOnly = true)
    public SearchReviewResult searchReviews(SearchReviewCommand command) {
        Slice<Review> reviews = reviewQueryRepository.findAllByLikeCountAndCreatedAtOrderBy(
                command.placeId(), command.lastLikeCount(), command.lastCreatedAt(), command.size(), command.sortKey()
        );

        return SearchReviewResult.from(reviews);
    }
}
