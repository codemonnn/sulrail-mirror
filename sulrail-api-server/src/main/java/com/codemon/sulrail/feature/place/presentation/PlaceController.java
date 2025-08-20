package com.codemon.sulrail.feature.place.presentation;

import com.codemon.sulrail.feature.place.application.PlaceAiService;
import com.codemon.sulrail.feature.place.application.PlaceService;
import com.codemon.sulrail.feature.place.application.command.RecommendPlaceCommand;
import com.codemon.sulrail.feature.place.application.command.SearchPlaceCommand;
import com.codemon.sulrail.feature.place.application.result.AllFirstCategoryResult;
import com.codemon.sulrail.feature.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.feature.place.application.result.RecommendPlaceResult;
import com.codemon.sulrail.feature.place.application.result.SearchPlaceResult;
import com.codemon.sulrail.feature.place.presentation.request.SearchPlaceRequest;
import com.codemon.sulrail.feature.place.presentation.response.AllFirstCategoryResponse;
import com.codemon.sulrail.feature.place.presentation.response.PlaceDetailResponse;
import com.codemon.sulrail.feature.place.presentation.response.RecommendPlaceResponse;
import com.codemon.sulrail.feature.place.presentation.response.SearchPlaceResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "플레이스")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/place")
public class PlaceController {
    private final PlaceService placeService;
    private final PlaceAiService placeAiService;

    @GetMapping("/{place-id}")
    public ResponseEntity<PlaceDetailResponse> getPlaceDetail(@PathVariable("place-id") Long placeId) {
        PlaceDetailResult result = placeService.getPlaceDetail(placeId);

        return ResponseEntity.ok(PlaceDetailResponse.from(result));
    }

    @GetMapping("/search")
    public ResponseEntity<SearchPlaceResponse> searchPlace(@Valid @ModelAttribute SearchPlaceRequest request) {
        SearchPlaceCommand command = request.toCommand();

        SearchPlaceResult result = placeService.searchPlaces(command);

        return ResponseEntity.ok(SearchPlaceResponse.from(result));
    }

    @GetMapping("/category")
    public ResponseEntity<AllFirstCategoryResponse> getAllFirstCategories() {
        AllFirstCategoryResult result = placeService.getAllFirstCategories();
        return ResponseEntity.ok(AllFirstCategoryResponse.from(result));
    }

    @GetMapping("/ai-recommend")
    public ResponseEntity<RecommendPlaceResponse> recommendPlace(
            @RequestParam(name = "schedule-id") Long scheduleId,
            @RequestParam(name = "date") LocalDate date
    ) {
        RecommendPlaceCommand command = new RecommendPlaceCommand(scheduleId, date);

        RecommendPlaceResult result = placeAiService.recommendPlace(command);

        return ResponseEntity.ok(RecommendPlaceResponse.from(result));
    }
}
