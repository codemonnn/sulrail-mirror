package com.codemon.sulrail.place.application.command;

public record PlaceSearchCommand(
        String keyword,
        Long firstCategoryId,
        String regionCode,
        Double lastRelevanceScore,
        Long lastPlaceId,
        Integer pageSize
) {
    public PlaceSearchCommand(String keyword, Long firstCategoryId, String regionCode, Double lastRelevanceScore, Long lastPlaceId, Integer pageSize) {
        this.keyword = keyword;
        this.firstCategoryId = firstCategoryId;
        this.regionCode = regionCode;
        this.lastRelevanceScore = lastRelevanceScore == null ? 100 : lastRelevanceScore;
        this.lastPlaceId = lastPlaceId == null ? 0 : lastPlaceId;
        this.pageSize = pageSize == null ? 20 : pageSize;
    }
}
