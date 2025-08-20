package com.codemon.sulrail.feature.place.application.result;

import com.codemon.sulrail.feature.place.domain.Place;

import java.util.List;
import java.util.Map;

public record RecommendPlaceResult (
        List<RecommendResult> recommends
) {
    public static RecommendPlaceResult of(Map<String, List<Place>> recommends, Map<Long, String> imageUrlByPlaceId) {
        List<RecommendResult> recommendResults = recommends.entrySet().stream()
                .map(entry -> RecommendResult.of(entry.getKey(), entry.getValue(), imageUrlByPlaceId))
                .toList();
        return new RecommendPlaceResult(recommendResults);
    }

    public record RecommendResult(
            String category,
            List<PlaceResult> places
    ) {
        public static RecommendResult of(String category, List<Place> places, Map<Long, String> imageUrlByPlaceId) {
            List<PlaceResult> placeResults = places.stream()
                    .map(place -> PlaceResult.of(place, imageUrlByPlaceId.get(place.getId())))
                    .toList();
            return new RecommendResult(category, placeResults);
        }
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
            String image
    ) {
        public static PlaceResult of(Place place, String imageUrl) {
            return new PlaceResult(
                    place.getId(),
                    place.getName(),
                    place.getStreetAddress(),
                    place.getLotAddress(),
                    place.getLatitude(),
                    place.getLongitude(),
                    place.getPlaceSecondCategory().getPlaceFirstCategory().getName(),
                    place.getPlaceSecondCategory().getName(),
                    imageUrl
            );
        }
    }
}
