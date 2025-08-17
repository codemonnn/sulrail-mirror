package com.codemon.sulrail.place.application.result;

import com.codemon.sulrail.place.domain.Review;
import com.codemon.sulrail.place.persistence.po.SearchPlacePo;

import java.util.List;
import java.util.Map;

public record SearchPlaceResult(
        List<PlaceResult> places,
        boolean hasNext
) {
    public static SearchPlaceResult of(SearchPlacePo po, Map<Long, String> imageUrlByPlaceId,Map<Long, int[]> reviewAggByPlaceId) {
        List<PlaceResult> places = po.places().stream()
                .map(p -> {
                    int[] agg = reviewAggByPlaceId.getOrDefault(p.placeId(), new int[]{0, 0});
                    int total = agg[0];
                    int positive = agg[1];
                    double ratio = total > 0 ? (positive * 100.0 / total) : 0.0;

                    return PlaceResult.of(
                            p,
                            total,
                            ratio,
                            imageUrlByPlaceId.getOrDefault(p.placeId(), null)
                    );
                })
                .toList();
        return new SearchPlaceResult(places, po.hasNext());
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
            String image,
            Double relevanceScore,
            Integer reviewCount,
            Double positiveRatio
    ) {
        public static PlaceResult of(SearchPlacePo.PlacePo place, int reviewCount, double positiveRatio, String imageUrl) {

            return new PlaceResult(
                    place.placeId(),
                    place.placeName(),
                    place.streetAddress(),
                    place.lotAddress(),
                    place.latitude(),
                    place.longitude(),
                    place.firstCategoryName(),
                    place.secondCategoryName(),
                    imageUrl,
                    place.relevanceScore(),
                    reviewCount,
                    positiveRatio
            );
        }
    }
}
