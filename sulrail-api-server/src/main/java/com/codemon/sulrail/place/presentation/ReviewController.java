package com.codemon.sulrail.place.presentation;

import com.codemon.sulrail.place.application.ReviewService;
import com.codemon.sulrail.place.application.command.SearchReviewCommand;
import com.codemon.sulrail.place.application.option.ReviewSortKey;
import com.codemon.sulrail.place.application.result.SearchReviewResult;
import com.codemon.sulrail.place.presentation.response.SearchReviewResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@Tag(name = "리뷰")
@RestController
@RequestMapping("")
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping("/place/{place-id}/review")
    public ResponseEntity<SearchReviewResponse> searchReviews(
            @PathVariable("place-id") Long placeId,
            @RequestParam(required = false) Integer lastLikeCount,
            @RequestParam(required = false) LocalDateTime lastCreatedAt,
            @RequestParam(required = false) ReviewSortKey sortKey,
            @RequestParam(required = false) Integer size
            ) {
        SearchReviewCommand command = SearchReviewCommand.builder()
                .placeId(placeId)
                .lastLikeCount(lastLikeCount)
                .lastCreatedAt(lastCreatedAt)
                .sortKey(sortKey)
                .size(size)
                .build();

        SearchReviewResult result = reviewService.searchReviews(command);

        return ResponseEntity.ok(SearchReviewResponse.from(result));
    }
}
