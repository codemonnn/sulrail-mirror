package com.codemon.sulrail.place.presentation;

import com.codemon.sulrail.place.application.PlaceService;
import com.codemon.sulrail.place.application.command.CreatePlaceReviewCommand;
import com.codemon.sulrail.place.application.command.PlaceSearchCommand;
import com.codemon.sulrail.place.application.result.AllFirstCategoryResult;
import com.codemon.sulrail.place.application.result.CreatePlaceReviewResult;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.application.result.PlaceSearchResult;
import com.codemon.sulrail.place.presentation.request.CreatePlaceReviewRequest;
import com.codemon.sulrail.place.presentation.request.PlaceSearchRequest;
import com.codemon.sulrail.place.presentation.response.AllFirstCategoryResponse;
import com.codemon.sulrail.place.presentation.response.CreatePlaceReviewResponse;
import com.codemon.sulrail.place.presentation.response.PlaceDetailResponse;
import com.codemon.sulrail.place.presentation.response.PlaceSearchResponse;
import com.codemon.sulrail.schedule.presentation.response.DeleteScheduleResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "플레이스")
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
        Pageable pageable = command.toPageable();
        PlaceSearchResult result = placeService.searchPlaces(command, pageable);

        return ResponseEntity.ok(PlaceSearchResponse.from(result));
    }

    @PostMapping("/{place-id}/review")
    public ResponseEntity<CreatePlaceReviewResponse> createReview(@PathVariable("place-id") Long placeId, @Valid @ModelAttribute CreatePlaceReviewRequest request) {
        CreatePlaceReviewCommand command = request.toCommand();
        CreatePlaceReviewResult result = placeService.createPlaceReview(placeId, command);
        CreatePlaceReviewResponse response = new CreatePlaceReviewResponse(result.success());

        return ResponseEntity.ok(response);

    }

    @GetMapping("/category")
    public ResponseEntity<AllFirstCategoryResponse> getAllFirstCategories() {
        AllFirstCategoryResult result = placeService.getAllFirstCategories();
        return ResponseEntity.ok(AllFirstCategoryResponse.from(result));
    }

}
