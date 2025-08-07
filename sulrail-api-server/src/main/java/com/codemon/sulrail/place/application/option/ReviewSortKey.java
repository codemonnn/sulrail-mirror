package com.codemon.sulrail.place.application.option;

import com.codemon.sulrail.place.domain.QReview;
import com.querydsl.core.types.OrderSpecifier;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ReviewSortKey {
    RECENT("CREATED_AT", false, QReview.review.created_at.desc()),
    MOST_LICKED("LIKE", false, QReview.review.likeCount.desc());

    private final String fieldName;
    private final Boolean isAsc;
    private final OrderSpecifier order;
}
