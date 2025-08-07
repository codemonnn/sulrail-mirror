package com.codemon.sulrail.place.application.option;

import com.codemon.sulrail.place.domain.QReview;
import com.querydsl.core.types.OrderSpecifier;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public enum ReviewSortKey {
    RECENT("CREATED_AT", false, List.of(QReview.review.created_at.desc())),
    MOST_LICKED("LIKE", false, List.of(QReview.review.likeCount.desc(), QReview.review.created_at.desc()));

    private final String fieldName;
    private final Boolean isAsc;
    private final List<OrderSpecifier<?>> orders;
}
