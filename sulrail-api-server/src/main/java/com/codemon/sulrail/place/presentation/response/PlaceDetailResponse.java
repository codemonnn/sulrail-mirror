package com.codemon.sulrail.place.presentation.response;

import com.codemon.sulrail.place.application.result.PlaceDetailResult;

import java.time.LocalTime;

public record PlaceDetailResponse(
        boolean success,
        Region region,
        PlaceCategory placeCategory,
        Place place,
        Review review
) {
    public static PlaceDetailResponse from(PlaceDetailResult result) {
        return new PlaceDetailResponse(
                true,
                Region.from(result.region()),
                PlaceCategory.from(result.placeCategory()),
                Place.from(result.place()),
                Review.from(result.review())
        );
    }

    public record Region(
            String sdName,
            String sggName,
            String umdName,
            String umdCode
    ) {
        public static Region from(PlaceDetailResult.RegionResult region) {
            return new Region(
                    region.sdName(),
                    region.sggName(),
                    region.umdName(),
                    region.umdCode()
            );
        }
    }

    public record PlaceCategory(
            Long placeFirstCategoryId,
            String placeFirstCategoryName,
            Long placeSecondCategoryId,
            String placeSecondCategoryName
    ) {
        public static PlaceCategory from(PlaceDetailResult.PlaceCategoryResult placeCategory) {
            return new PlaceCategory(
                    placeCategory.firstCategoryid(),
                    placeCategory.firstCategoryName(),
                    placeCategory.secondCategoryId(),
                    placeCategory.secondCategoryName()
            );
        }
    }

    public record Place(
            Long id,
            String name,
            String image,
            String streetAddress,
            String lotAddress,
            LocalTime startTime,
            LocalTime endTime,
            Double latitude,
            Double longitude
    ) {
        public static Place from(PlaceDetailResult.PlaceResult place) {
            return new Place(
                    place.id(),
                    place.name(),
                    place.image(),
                    place.streetAddress(),
                    place.lotAddress(),
                    place.startTime(),
                    place.endTime(),
                    place.latitude(),
                    place.longitude()
            );
        }
    }

    record Review(
        Integer count,
        Double positiveRatio
    ) {
        static Review from(PlaceDetailResult.ReviewResult result) {
            return new Review(result.reviewCount(), result.positiveRatio());
        }
    }
}
