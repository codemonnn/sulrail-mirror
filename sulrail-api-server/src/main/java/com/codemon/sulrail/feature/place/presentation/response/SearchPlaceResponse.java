package com.codemon.sulrail.feature.place.presentation.response;

import com.codemon.sulrail.feature.place.application.result.SearchPlaceResult;

import java.util.List;

public record SearchPlaceResponse(
        boolean success,
        boolean hasNext,
        List<Place> places
) {

    public static SearchPlaceResponse from(SearchPlaceResult result) {
        List<Place> placeList = result.places().stream()
                .map(Place::from)
                .toList();
        return new SearchPlaceResponse(true, result.hasNext(), placeList);
    }

    public record Place(
            Long id,
            String name,
            String streetAddress,
            String lotAddress,
            Double latitude,
            Double longitude,
            String firstCategoryName,
            String SecondCategoryName,
            String image,
            Double relevanceScore,
            Integer reviewCount,
            Double positiveRatio
    ) {
        public static Place from(SearchPlaceResult.PlaceResult result) {
            return new Place(
                    result.id(),
                    result.name(),
                    result.streetAddress(),
                    result.lotAddress(),
                    result.latitude(),
                    result.longitude(),
                    result.firstCategoryName(),
                    result.secondCategoryName(),
                    result.image(),
                    result.relevanceScore(),
                    result.reviewCount(),
                    result.positiveRatio()
            );
        }
    }
}
