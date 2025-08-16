package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.place.persistence.po.SearchPlacePo;

import java.util.List;
import java.util.Map;

public record SearchPlaceResult(
        List<PlaceResult> places,
        boolean hasNext
) {
    public static SearchPlaceResult of(SearchPlacePo po, Map<Long, String> imageUrlByPlaceId) {
        List<PlaceResult> places = po.places().stream()
                .map(p -> PlaceResult.of(p, imageUrlByPlaceId.getOrDefault(p.placeId(), null)))
                .toList();

        return new SearchPlaceResult(places, po.hasNext());
    }

    public record PlaceResult(
            Long id,
            String name,
            String streetAddress,
            String lotAddress,
            Double latitude,
            Double longitude,
            String firstCategoryName,
            String secondCategoryName,
            String image,
            Double relevanceScore
    ) {
        public static PlaceResult of(SearchPlacePo.PlacePo place, String imageUrl) {
            return new PlaceResult(
                    place.placeId(),
                    place.placeName(),
                    place.streetAddress(),
                    place.lotAddress(),
                    place.latitude(),
                    place.longitude(),
                    place.firstCategoryName(),
                    place.secondCategoryName(),
                    imageUrl,
                    place.relevanceScore()
            );
        }
    }
}
