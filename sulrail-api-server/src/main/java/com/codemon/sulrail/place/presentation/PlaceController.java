package com.codemon.sulrail.place.presentation;

import com.codemon.sulrail.place.application.PlaceService;
import com.codemon.sulrail.place.application.command.PlaceSearchCommand;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.application.result.PlaceSearchResult;
import com.codemon.sulrail.place.presentation.request.PlaceSearchRequest;
import com.codemon.sulrail.place.presentation.response.PlaceDetailResponse;
import com.codemon.sulrail.place.presentation.response.PlaceSearchResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
    public ResponseEntity<PlaceSearchResponse> searchPlace(@Valid @ModelAttribute PlaceSearchRequest request) {
        PlaceSearchCommand command = request.toCommand();

        int pageSize = (request.size() != null) ? request.size() : 20;
        Pageable pageable = PageRequest.of(0, pageSize);

        PlaceSearchResult result = placeService.searchPlaces(command, pageable);

        return ResponseEntity.ok(PlaceSearchResponse.from(result));
    }

}
