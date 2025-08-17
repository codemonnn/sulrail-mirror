package com.codemon.sulrail.place.presentation.response;

import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.domain.Menu;

import java.time.LocalTime;
import java.util.List;

public record PlaceDetailResponse(
        boolean success,
        Region region,
        PlaceCategory placeCategory,
        Place place,
        Review review,
        List<Menu> menus
) {
    public static PlaceDetailResponse from(PlaceDetailResult result) {
        return new PlaceDetailResponse(
                true,
                Region.from(result.region()),
                PlaceCategory.from(result.placeCategory()),
                Place.from(result.place()),
                Review.from(result.review()),
                result.menus() == null ? List.of() : result.menus().stream().map(Menu::from).toList()
        );
    }

    record Region(
            String sdName,
            String sggName,
            String umdName,
            String umdCode
    ) {
        static Region from(PlaceDetailResult.RegionResult region) {
            return new Region(
                    region.sdName(),
                    region.sggName(),
                    region.umdName(),
                    region.umdCode()
            );
        }
    }

    record PlaceCategory(
            Long placeFirstCategoryId,
            String placeFirstCategoryName,
            Long placeSecondCategoryId,
            String placeSecondCategoryName
    ) {
        static PlaceCategory from(PlaceDetailResult.PlaceCategoryResult placeCategory) {
            return new PlaceCategory(
                    placeCategory.firstCategoryid(),
                    placeCategory.firstCategoryName(),
                    placeCategory.secondCategoryId(),
                    placeCategory.secondCategoryName()
            );
        }
    }

    record Place(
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
        static Place from(PlaceDetailResult.PlaceResult place) {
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

    record Menu(
        String name,
        Integer pirce
    ){
        static Menu from(PlaceDetailResult.MenuResult result) {
            return new Menu(result.name(), result.price());
        }
    }
}
