package com.codemon.sulrail.place.presentation;

import com.codemon.sulrail.place.application.PlaceService;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.presentation.response.PlaceDetailResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "place")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/place")
public class PlaceController {
    private final PlaceService placeService;

    @GetMapping("/{place-id}")
    public PlaceDetailResponse getPlaceDetail(@PathVariable("place-id") Long placeId) {
        PlaceDetailResult result = placeService.getPlaceDetail(placeId);

        return PlaceDetailResponse.from(
                true,
                PlaceDetailResponse.Region.from(result.region()),
                PlaceDetailResponse.PlaceCategory.from(result.placeCategory()),
                PlaceDetailResponse.Place.from(result.place())
        );

    }
}
