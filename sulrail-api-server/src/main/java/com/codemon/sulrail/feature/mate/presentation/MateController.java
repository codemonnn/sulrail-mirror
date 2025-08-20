package com.codemon.sulrail.feature.mate.presentation;

import com.codemon.sulrail.feature.mate.application.command.AcceptApplicationCommand;
import com.codemon.sulrail.feature.mate.application.command.BookmarkMateCommand;
import com.codemon.sulrail.feature.mate.application.command.CancelBookmarkCommand;
import com.codemon.sulrail.feature.mate.application.command.EditMateRecruitmentCommand;
import com.codemon.sulrail.feature.mate.application.command.RecruitMateCommand;
import com.codemon.sulrail.feature.mate.application.command.SearchMateRecruitmentCommand;
import com.codemon.sulrail.feature.mate.application.result.CreateMateReviewResult;
import com.codemon.sulrail.feature.mate.application.result.MateDashboardResult;
import com.codemon.sulrail.feature.mate.application.result.SearchMateRecruitmentDetailResult;
import com.codemon.sulrail.feature.mate.application.result.SearchMateRecruitmentPlanResult;
import com.codemon.sulrail.feature.mate.application.result.SearchMateRecruitmentResult;
import com.codemon.sulrail.feature.mate.application.result.SearchRevieweeResult;
import com.codemon.sulrail.feature.mate.presentation.request.AcceptApplicationRequest;
import com.codemon.sulrail.feature.mate.presentation.request.ApplyMateRequest;
import com.codemon.sulrail.feature.mate.presentation.request.BookmarkMateRequest;
import com.codemon.sulrail.feature.mate.application.MateReviewService;
import com.codemon.sulrail.feature.mate.application.MateService;
import com.codemon.sulrail.feature.mate.presentation.request.CreateMateReviewRequest;
import com.codemon.sulrail.feature.mate.presentation.request.RecruitMateRequest;
import com.codemon.sulrail.feature.mate.presentation.request.SearchMateRecruitmentRequest;
import com.codemon.sulrail.feature.mate.presentation.request.EditMateRecruitmentRequest;
import com.codemon.sulrail.feature.mate.presentation.response.AcceptApplicationResponse;
import com.codemon.sulrail.feature.mate.presentation.response.ApplyMateResponse;
import com.codemon.sulrail.feature.mate.presentation.response.BookmarkMateResponse;
import com.codemon.sulrail.feature.mate.presentation.response.CancelBookmarkResponse;
import com.codemon.sulrail.feature.mate.presentation.response.EditMateRecruitmentResponse;
import com.codemon.sulrail.feature.mate.presentation.response.MateDashboardResponse;
import com.codemon.sulrail.feature.mate.presentation.response.RecruitMateResponse;
import com.codemon.sulrail.feature.mate.presentation.response.SearchMateRecruitmentDetailResponse;
import com.codemon.sulrail.feature.mate.presentation.response.SearchMateRecruitmentPlanResponse;
import com.codemon.sulrail.feature.mate.presentation.response.SearchMateRecruitmentResponse;
import com.codemon.sulrail.feature.mate.presentation.response.SearchRevieweeResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "동행")
@RestController
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@RequestMapping("/mate")
public class MateController {
    private final MateService mateService;
    private final MateReviewService mateReviewService;

    @PostMapping
    public ResponseEntity<RecruitMateResponse> recruitMate(@RequestBody @Valid RecruitMateRequest request) {
        RecruitMateCommand command = request.toCommand();

        mateService.recruitMate(command);

        return ResponseEntity.ok(new RecruitMateResponse(true));
    }

    @GetMapping
    public ResponseEntity<SearchMateRecruitmentResponse> searchMateRecruitments(@ModelAttribute SearchMateRecruitmentRequest request) {
        SearchMateRecruitmentCommand command = request.toCommand();

        SearchMateRecruitmentResult result = mateService.searchRecruitment(command);

        return ResponseEntity.ok(SearchMateRecruitmentResponse.from(result));
    }

    @GetMapping("/{mate-recruitment-id}")
    public ResponseEntity<SearchMateRecruitmentDetailResponse> searchDetail(@PathVariable("mate-recruitment-id") Long mateRecruitmentId) {
        SearchMateRecruitmentDetailResult result = mateService.searchDetail(mateRecruitmentId);

        return ResponseEntity.ok(SearchMateRecruitmentDetailResponse.from(result));
    }

    @PatchMapping("/{mate-recruitment-id}")
    public ResponseEntity<EditMateRecruitmentResponse> EditMateRecruitment(
            @PathVariable("mate-recruitment-id") Long recruitmentId,
            @RequestBody @Valid EditMateRecruitmentRequest request) {
        EditMateRecruitmentCommand command = request.toCommand(recruitmentId);

        mateService.editMateRecruitment(command);

        return ResponseEntity.ok(new EditMateRecruitmentResponse(true));
    }

    @GetMapping("/{mate-recruitment-id}/plan")
    public ResponseEntity<SearchMateRecruitmentPlanResponse> searchPlan(@PathVariable("mate-recruitment-id") Long mateRecruitmentId) {
        SearchMateRecruitmentPlanResult result = mateService.searchPlanOfMateRecruitment(mateRecruitmentId);

        return ResponseEntity.ok(SearchMateRecruitmentPlanResponse.from(result));
    }

    @PostMapping("/bookmark")
    public ResponseEntity<BookmarkMateResponse> bookmark(@RequestBody @Valid BookmarkMateRequest request) {
        BookmarkMateCommand command = request.toCommand();

        mateService.bookmark(command);

        return ResponseEntity.ok(new BookmarkMateResponse(true));
    }

    @DeleteMapping("/bookmark/{mate-recruitment-id}")
    public ResponseEntity<CancelBookmarkResponse> cancelBookmark(@PathVariable("mate-recruitment-id") Long mateRecruitmentId) {
        CancelBookmarkCommand command = new CancelBookmarkCommand(mateRecruitmentId);

        mateService.cancelBookmark(command);

        return ResponseEntity.ok(new CancelBookmarkResponse(true));
    }

    @PostMapping("/application")
    public ResponseEntity<ApplyMateResponse> apply(@RequestBody @Valid ApplyMateRequest request) {
        Long chatRoomId = mateService.apply(request.mateRecruitmentId());

        return ResponseEntity.status(HttpStatus.CREATED).body(new ApplyMateResponse(true, chatRoomId));
    }

    @PostMapping("/participant")
    public ResponseEntity<AcceptApplicationResponse> acceptApplication(@RequestBody @Valid AcceptApplicationRequest request) {
        AcceptApplicationCommand command = request.toCommand();

        Long chatRoomId = mateService.acceptApplication(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(new AcceptApplicationResponse(true, chatRoomId));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<MateDashboardResponse> getDashboard() {
        MateDashboardResult result = mateService.getMateDashboard();

        return ResponseEntity.ok(MateDashboardResponse.from(result));
    }

    @PostMapping("/mate-review")
    public ResponseEntity<CreateMateReviewResult> createMateReview(@RequestBody @Valid CreateMateReviewRequest request) {
        mateReviewService.createReviews(request.toCommand());

        return ResponseEntity.ok(new CreateMateReviewResult(true));
    }

    @GetMapping("/{mate-recruitment-id}/reviewee")
    public ResponseEntity<SearchRevieweeResponse> createMateReview(@PathVariable("mate-recruitment-id") Long mateRecruitmentId) {
        SearchRevieweeResult result = mateReviewService.searchRevieweeResult(mateRecruitmentId);

        return ResponseEntity.ok(SearchRevieweeResponse.from(result));
    }
}
