package com.codemon.sulrail.feature.place.application.command;

public record SearchPlaceCommand(
        String keyword,
        Long firstCategoryId,
        String regionCode,
        Double lastRelevanceScore,
        Long lastPlaceId,
        Integer pageSize
) {
    public SearchPlaceCommand(String keyword, Long firstCategoryId, String regionCode, Double lastRelevanceScore, Long lastPlaceId, Integer pageSize) {
        this.keyword = keyword;
        this.firstCategoryId = firstCategoryId;
        this.regionCode = regionCode;
        this.lastRelevanceScore = lastRelevanceScore == null ? 100 : lastRelevanceScore;
        this.lastPlaceId = lastPlaceId == null ? 0 : lastPlaceId;
        this.pageSize = pageSize == null ? 20 : pageSize;
    }
}
