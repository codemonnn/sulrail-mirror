package com.codemon.sulrail.feature.place.application.option;

import com.codemon.sulrail.feature.place.domain.QReview;
import com.querydsl.core.types.OrderSpecifier;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ReviewSortKey {
    RECENT("CREATED_AT", false, List.of(QReview.review.createdAt.desc())),
    MOST_LICKED("LIKE", false, List.of(QReview.review.likeCount.desc(), QReview.review.createdAt.desc()));

    private final String fieldName;
    private final Boolean isAsc;
    private final List<OrderSpecifier<?>> orders;
}
