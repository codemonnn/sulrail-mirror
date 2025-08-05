package com.codemon.sulrail.place.presentation;

import com.codemon.sulrail.place.application.PlaceService;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.application.result.PlaceSearchResult;
import com.codemon.sulrail.place.presentation.response.PlaceDetailResponse;
import com.codemon.sulrail.place.presentation.response.PlaceSearchResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "place")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/place")
public class PlaceController {
    private final PlaceService placeService;

    @GetMapping("/{place-id}")
    public ResponseEntity<PlaceDetailResponse> getPlaceDetail(@PathVariable("place-id") Long placeId) {
        PlaceDetailResult result = placeService.getPlaceDetail(placeId);

        return ResponseEntity.ok(PlaceDetailResponse.from(result));
    }

    @GetMapping("/search")
    public ResponseEntity<PlaceSearchResponse> searchPlace(
            @RequestParam String keyword,
            @RequestParam(required = false) Long firstCategoryId,
            @RequestParam(required = false) String code,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long lastPlaceId
    ) {
        Pageable pageable = PageRequest.of(0, size);
        PlaceSearchResult result = placeService.searchPlaces(keyword, firstCategoryId, code, pageable, lastPlaceId);

        return ResponseEntity.ok(PlaceSearchResponse.from(result));
    }

}
