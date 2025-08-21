package com.codemon.sulrail.feature.place.persistence;

import com.codemon.sulrail.feature.place.application.option.ReviewSortKey;
import com.codemon.sulrail.feature.place.domain.Review;
import com.codemon.sulrail.feature.place.domain.QReview;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewQueryRepository {
    private final JPAQueryFactory jpaQueryFactory;

    public Slice<Review> findAllByLikeCountAndCreatedAtOrderBy(
            Long placeId,
            Integer lastLikeCount,
            LocalDateTime lastCreatedAt,
            Integer size,
            ReviewSortKey sortKey
    ) {
        List<Review> reviews = jpaQueryFactory.query()
                .select(QReview.review)
                .from(QReview.review)
                .join(QReview.review.schedule).fetchJoin()
                .join(QReview.review.schedule.owner).fetchJoin()
                .where(
                        offset(lastLikeCount, lastCreatedAt, sortKey),
                        QReview.review.place.id.eq(placeId),
                        QReview.review.isDeleted.isFalse()
                )
                .limit(size + 1)
                .orderBy(sortKey.getOrders().toArray(OrderSpecifier[]::new))
                .fetch();

        boolean hasNext = reviews.size() > size;
        if (hasNext) {
            reviews.removeLast();
        }

        return new SliceImpl<>(reviews, Pageable.unpaged(), hasNext);
    }

    private BooleanExpression offset(Integer lastLikeCount, LocalDateTime lastCreatedAt, ReviewSortKey sortKey) {
        if (sortKey == ReviewSortKey.RECENT) {
            return QReview.review.createdAt.before(lastCreatedAt);
        }

        if (sortKey == ReviewSortKey.MOST_LICKED) {
            return QReview.review.likeCount.loe(lastLikeCount).and(QReview.review.createdAt.before(lastCreatedAt));
        }

        return null;
    }
}
