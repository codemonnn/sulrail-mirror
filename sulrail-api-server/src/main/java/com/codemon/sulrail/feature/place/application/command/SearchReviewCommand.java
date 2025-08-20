package com.codemon.sulrail.feature.place.application.command;

import com.codemon.sulrail.feature.place.application.option.ReviewSortKey;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record SearchReviewCommand(
        Long placeId,
        Integer lastLikeCount,
        LocalDateTime lastCreatedAt,
        Integer size,
        ReviewSortKey sortKey
) {
    public SearchReviewCommand(Long placeId, Integer lastLikeCount, LocalDateTime lastCreatedAt, Integer size, ReviewSortKey sortKey) {
        this.placeId = placeId;
        this.lastLikeCount = lastLikeCount == null ? Integer.MAX_VALUE : lastLikeCount;
        this.lastCreatedAt = lastCreatedAt == null ? LocalDateTime.now() : lastCreatedAt;
        this.size = size == null ? 8 : size;
        this.sortKey = sortKey == null ? ReviewSortKey.MOST_LICKED : sortKey;
    }
}
