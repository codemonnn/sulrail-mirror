package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.PlaceFirstCategory;
import com.codemon.sulrail.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.place.domain.Review;
import com.codemon.sulrail.region.domain.Region;

import java.time.LocalTime;
import java.util.List;

public record PlaceDetailResult(
        RegionResult region,
        PlaceCategoryResult placeCategory,
        PlaceResult place,
        ReviewResult review
) {
    public static PlaceDetailResult of(Place place, List<Review> reviews) {
        return new PlaceDetailResult(
                RegionResult.from(place.getRegion()),
                PlaceCategoryResult.of(place.getPlaceSecondCategory().getPlaceFirstCategory(), place.getPlaceSecondCategory()),
                PlaceResult.from(place),
                ReviewResult.of(reviews)
        );
    }

    public record RegionResult(
            String sdName,
            String sggName,
            String umdName,
            String umdCode
    ) {
        public static RegionResult from(Region region) {
            return new RegionResult(
                    region.getSdName(),
                    region.getSggName(),
                    region.getUmdName(),
                    region.getCode()
            );
        }
    }

    public record PlaceCategoryResult(
            Long firstCategoryid,
            String firstCategoryName,
            Long secondCategoryId,
            String secondCategoryName
    ) {
        public static PlaceCategoryResult of(PlaceFirstCategory placeFirstCategory, PlaceSecondCategory placeSecondCategory) {
            return new PlaceCategoryResult(
                    placeFirstCategory.getId(),
                    placeFirstCategory.getName(),
                    placeSecondCategory.getId(),
                    placeSecondCategory.getName()
            );

        }
    }

    public record PlaceResult(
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
        public static PlaceResult from(Place place) {
            return new PlaceResult(
                    place.getId(),
                    place.getName(),
                    null,   // 추후 리뷰기능 구현 후 리뷰에서 가져 올 예정
                    place.getStreetAddress(),
                    place.getLotAddress(),
                    place.getStartTime(),
                    place.getEndTime(),
                    place.getLatitude(),
                    place.getLongitude()
            );
        }
    }

    public record ReviewResult(
            Integer reviewCount,
            Double positiveRatio
    ) {
        public static ReviewResult of(List<Review> reviews) {
            Double positiveRatio = reviews.isEmpty()
                    ? null
                    : reviews.stream().filter(r -> r.getRating() > 3).count() / (double) reviews.size() * 100;

            return new ReviewResult(reviews.size(), positiveRatio);
        }
    }
}
