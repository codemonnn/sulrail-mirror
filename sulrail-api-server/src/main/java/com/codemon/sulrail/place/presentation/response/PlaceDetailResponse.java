package com.codemon.sulrail.place.presentation.response;

public record PlaceDetailResponse(
        boolean success,
        Result result
) {
    public static PlaceDetailResponse from(
            boolean success,
            Result result
    ) {
        return new PlaceDetailResponse(success, result);
    }

    public record Result(
            Region region,
            PlaceCategory placeCategory,
            Place place
    ) {}

    public record Region(
            String sdName,
            String sggName,
            String umdName,
            String umdCode
    ) {}

    public record PlaceCategory(
            Long id,
            String name
    ) {}

    public record Place(
            String name,
            String image,
            String address,
            String startTime,
            String endTime,
            Double latitude,
            Double longitude
    ) {}
}
