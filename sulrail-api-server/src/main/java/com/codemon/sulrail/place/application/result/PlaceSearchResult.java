package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.place.domain.Place;
import org.springframework.data.domain.Slice;

import java.util.List;
import java.util.Map;

public record PlaceSearchResult(
        List<PlaceResult> places,
        boolean hasNext
) {
    public static PlaceSearchResult from(Slice<Place> slice, Map<Long, String> imageUrlByPlaceId) {
        List<PlaceResult> resultList = slice.getContent().stream()
                .map(p -> PlaceResult.from(p,
                        imageUrlByPlaceId != null ? imageUrlByPlaceId.get(p.getId()) : null))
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
            String secondCategoryName,
            String image
    ) {
        public static PlaceResult from(Place place, String imageUrl) {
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
