package com.codemon.sulrail.feature.place.application.result;

import com.codemon.sulrail.feature.place.domain.Menu;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.place.domain.PlaceFirstCategory;
import com.codemon.sulrail.feature.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.feature.place.domain.Review;
import com.codemon.sulrail.feature.region.domain.Region;

import java.time.LocalTime;
import java.util.List;

public record PlaceDetailResult(
        RegionResult region,
        PlaceCategoryResult placeCategory,
        PlaceResult place,
        ReviewResult review,
        List<MenuResult> menus
) {
    public static PlaceDetailResult of(Place place, List<Review> reviews, String imageUrl, List<Menu> menus) {
        return new PlaceDetailResult(
                RegionResult.from(place.getRegion()),
                PlaceCategoryResult.of(
                        place.getPlaceSecondCategory().getPlaceFirstCategory(),
                        place.getPlaceSecondCategory()
                ),
                PlaceResult.from(place, imageUrl),
                ReviewResult.of(reviews),
                menus == null ? List.of() : menus.stream().map(MenuResult::from).toList()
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
        public static PlaceResult from(Place place, String imageUrl) {
            return new PlaceResult(
                    place.getId(),
                    place.getName(),
                    imageUrl,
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

    public record MenuResult(
        String name,
        Integer price
    ){
        public static MenuResult from(Menu menu) {
            return new MenuResult(
                    menu.getName(),
                    menu.getPrice()
            );
        }
    }
}
