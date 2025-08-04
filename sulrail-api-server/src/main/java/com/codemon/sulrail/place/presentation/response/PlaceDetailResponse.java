package com.codemon.sulrail.place.presentation.response;

import com.codemon.sulrail.place.application.result.PlaceDetailResult;

import java.time.LocalTime;

public record PlaceDetailResponse(
        boolean success,
        Result result
) {
    public static PlaceDetailResponse from(Result result) {

        return new PlaceDetailResponse(true, result);
    }

    public record Result(
            Region region,
            PlaceCategory placeCategory,
            Place place
    ) {
        public static Result from(PlaceDetailResult result) {
            return new Result(
                    Region.from(result.region()),
                    PlaceCategory.from(result.placeCategory()),
                    Place.from(result.place())
            );
        }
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
            Long id,
            String name
    ) {
        public static PlaceCategory from(PlaceDetailResult.PlaceCategoryResult placeCategory) {
            return new PlaceCategory(
                    placeCategory.id(),
                    placeCategory.name()
            );
        }
    }

    public record Place(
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
}
