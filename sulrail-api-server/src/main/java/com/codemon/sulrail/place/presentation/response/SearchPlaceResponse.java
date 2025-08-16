package com.codemon.sulrail.place.presentation.response;

import com.codemon.sulrail.place.application.result.PlaceSearchResult;

import java.util.List;

public record SearchPlaceResponse(
        boolean success,
        boolean hasNext,
        List<Place> places
) {

    public static SearchPlaceResponse from(PlaceSearchResult result) {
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
            Double relevanceScore
    ) {
        public static Place from(PlaceSearchResult.PlaceResult result) {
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
                    result.relevanceScore()
            );
        }
    }
}
