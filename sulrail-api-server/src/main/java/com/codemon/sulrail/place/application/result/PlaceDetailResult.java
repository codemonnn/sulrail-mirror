package com.codemon.sulrail.place.application.result;

public record PlaceDetailResult(
        Region region,
        PlaceCategory placeCategory,
        Place place
) {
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
