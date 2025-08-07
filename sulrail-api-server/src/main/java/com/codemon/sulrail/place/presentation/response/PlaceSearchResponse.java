package com.codemon.sulrail.place.presentation.response;

import com.codemon.sulrail.place.application.result.PlaceSearchResult;

import java.util.List;

public record PlaceSearchResponse(
        boolean success,
        List<Place> places,
        boolean hasNext
) {

    public static PlaceSearchResponse from(PlaceSearchResult result) {
        List<Place> placeList = result.places().stream()
                .map(Place::from)
                .toList();
        return new PlaceSearchResponse(true, placeList, result.hasNext());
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
            String image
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
                    result.image()
            );
        }
    }
}
