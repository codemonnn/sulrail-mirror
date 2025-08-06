package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.place.domain.Place;
import org.springframework.data.domain.Slice;

import java.util.List;

public record PlaceSearchResult(
        List<PlaceResult> places,
        boolean hasNext
) {

    public static PlaceSearchResult from(Slice<Place> slice) {
        List<PlaceResult> resultList = slice.getContent().stream()
                .map(PlaceResult::from)
                .toList();
        return new PlaceSearchResult(resultList, slice.hasNext());
    }

    public record PlaceResult(
            Long id,
            String name,
            String streetAddress,
            String lotAddress,
            Double latitude,
            Double longitude,
            String firstCategoryName,
            String secondCategoryName
    ) {

        public static PlaceResult from(Place place) {
            return new PlaceResult(
                    place.getId(),
                    place.getName(),
                    place.getStreetAddress(),
                    place.getLotAddress(),
                    place.getLatitude(),
                    place.getLongitude(),
                    place.getPlaceSecondCategory().getPlaceFirstCategory().getName(),
                    place.getPlaceSecondCategory().getName()
            );
        }
    }
}
