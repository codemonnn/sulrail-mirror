package com.codemon.sulrail.place.presentation;

import com.codemon.sulrail.place.application.ReviewService;
import com.codemon.sulrail.place.application.command.CreatePlaceReviewCommand;
import com.codemon.sulrail.place.application.command.ReviewRecommendCommand;
import com.codemon.sulrail.place.application.command.ReviewRecommendDeleteCommand;
import com.codemon.sulrail.place.application.command.SearchReviewCommand;
import com.codemon.sulrail.place.application.option.ReviewSortKey;
import com.codemon.sulrail.place.application.result.CreatePlaceReviewResult;
import com.codemon.sulrail.place.application.result.ReviewRecommendDeleteResult;
import com.codemon.sulrail.place.application.result.SearchReviewResult;
import com.codemon.sulrail.place.presentation.request.CreatePlaceReviewRequest;
import com.codemon.sulrail.place.presentation.request.ReviewRecommendDeleteRequest;
import com.codemon.sulrail.place.presentation.response.CreatePlaceReviewResponse;
import com.codemon.sulrail.place.presentation.response.ReviewRecommendDeleteResponse;
import com.codemon.sulrail.place.presentation.response.ReviewRecommendResponse;
import com.codemon.sulrail.place.presentation.response.SearchReviewResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@Tag(name = "리뷰")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping("/place/{place-id}/review")
    public ResponseEntity<CreatePlaceReviewResponse> createReview(
            @PathVariable("place-id") Long placeId,
            @Valid @ModelAttribute CreatePlaceReviewRequest request
    ) {
        CreatePlaceReviewCommand command = request.toCommand(placeId);
        CreatePlaceReviewResult result = reviewService.createPlaceReview(command);
        return ResponseEntity.ok(CreatePlaceReviewResponse.from(result));
    }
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

    @PostMapping("place/review/{review-id}/recommend")
    public ResponseEntity<ReviewRecommendResponse> reviewRecommend(@PathVariable("review-id") Long reviewId) {
        ReviewRecommendCommand command = new ReviewRecommendCommand(reviewId);
        boolean success = reviewService.reviewRecommend(command);
        return ResponseEntity.ok(new ReviewRecommendResponse(success));
    }

    @DeleteMapping("place/review/{review-id}/recommend")
    public ResponseEntity<ReviewRecommendDeleteResponse> cancel(@PathVariable("review-id") Long reviewId) {
        ReviewRecommendDeleteCommand command = new ReviewRecommendDeleteCommand(reviewId);
        ReviewRecommendDeleteResult result = reviewService.cancel(command);
        return ResponseEntity.ok(new ReviewRecommendDeleteResponse(result.success()));
    }
}
