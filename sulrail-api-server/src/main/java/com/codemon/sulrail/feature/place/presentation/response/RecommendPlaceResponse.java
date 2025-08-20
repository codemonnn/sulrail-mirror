package com.codemon.sulrail.feature.place.presentation.response;

import com.codemon.sulrail.feature.place.application.result.RecommendPlaceResult;

import java.util.List;

public record RecommendPlaceResponse(
        Boolean success,
        List<Recommend> recommends
) {
    public static RecommendPlaceResponse from(RecommendPlaceResult result) {
        List<Recommend> recommends = result.recommends().stream().map(Recommend::from).toList();
        return new RecommendPlaceResponse(true, recommends);
    }

    public record Recommend(
            String category,
            List<Place> places
    ) {
        public static Recommend from(RecommendPlaceResult.RecommendResult result) {
            List<Place> places = result.places().stream().map(Place::from).toList();
            return new Recommend(result.category(), places);
        }

    }

    public record Place(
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
        public static Place from(RecommendPlaceResult.PlaceResult result) {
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
