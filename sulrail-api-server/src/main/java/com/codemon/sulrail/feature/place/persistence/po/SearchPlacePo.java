package com.codemon.sulrail.feature.place.persistence.po;

import java.time.LocalTime;
import java.util.List;

public record SearchPlacePo(
    List<PlacePo> places,
    Boolean hasNext
) {
    public record PlacePo(
            Double relevanceScore,
            Long placeId,
            Long firstCategoryId,
            String firstCategoryName,
            Long secondCategoryId,
            String secondCategoryName,
            String placeName,
            LocalTime startTime,
            String lotAddress,
            String streetAddress,
            Double latitude,
            Double longitude
    ) {}
}
