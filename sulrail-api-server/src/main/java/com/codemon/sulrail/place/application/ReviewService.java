package com.codemon.sulrail.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.infra.file.application.FileStore;
import com.codemon.sulrail.infra.file.application.command.UploadFileCommand;
import com.codemon.sulrail.infra.file.domain.FileType;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.place.application.command.CreatePlaceReviewCommand;
import com.codemon.sulrail.place.application.command.SearchReviewCommand;
import com.codemon.sulrail.place.application.result.CreatePlaceReviewResult;
import com.codemon.sulrail.place.application.result.SearchReviewResult;
import com.codemon.sulrail.place.domain.OcrFailReason;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.PlaceFirstCategory;
import com.codemon.sulrail.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.place.domain.Review;
import com.codemon.sulrail.place.domain.ReviewImage;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.persistence.ReviewImageRepository;
import com.codemon.sulrail.place.persistence.ReviewQueryRepository;
import com.codemon.sulrail.place.persistence.ReviewRepository;
import com.codemon.sulrail.place.util.AddressMatcher;
import com.codemon.sulrail.schedule.domain.Schedule;
import com.codemon.sulrail.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.threeten.bp.Duration;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final ReviewImageRepository reviewImageRepository;
    private final ReviewQueryRepository reviewQueryRepository;
    private final ScheduleRepository scheduleRepository;
    private final PlaceRepository placeRepository;
    private final MemberRepository memberRepository;
    private final FileStore fileStore;
    private final AddressMatcher addressMatcher;
    private final MenuService menuService;

    public CreatePlaceReviewResult createPlaceReview(CreatePlaceReviewCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member requester = memberRepository.getReferenceById(requesterId);

        Schedule schedule = scheduleRepository
                .findWithOwnerByIdAndIsDeletedFalse(command.scheduleId())
                .orElseThrow(() -> new SulrailException(
                        ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, command.scheduleId().toString()));

        // 스케줄 작성자만 가능
        if (!schedule.getOwner().equals(requester)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN_NOT_OWNER);
        }

        Place place = placeRepository.findById(command.placeId())
                .orElseThrow(() -> new SulrailException(
                        PlaceErrorCode.NOT_FOUND_PLACE_ID, command.placeId().toString()));

        // ===== OCR 인증(실패해도 리뷰는 저장) =====
        MultipartFile receipt = command.receiptImage();

        AddressMatcher.Verification ver = addressMatcher.verify( // AddressMatcher 쓰면 타입만 변경
                receipt,
                place.getName(),
                place.getStreetAddress(), // 도로명
                place.getLotAddress(),    // 지번
                Duration.ofSeconds(10)
        );

        boolean isVerified = ver.verified();
        String ocrText = ver.ocrText();         // 성공일 때만 값 있음
        OcrFailReason reason = ver.reason();    // 실패 사유(enum) — 성공이면 null

        // ===== 리뷰 저장 =====
        Review review = Review.builder()
                .schedule(schedule)
                .place(place)
                .rating(command.rating())
                .content(command.content())
                .isVerified(isVerified)
                .build();

        reviewRepository.save(review);

        // ===== 리뷰 이미지 저장 =====
        List<String> imageUrls = saveReviewImages(command.images(), review.getId());
        for (int i = 0; i < imageUrls.size(); i++) {
            ReviewImage reviewImage = new ReviewImage(review, imageUrls.get(i), (short) (i + 1));
            reviewImageRepository.save(reviewImage);
        }

        // ===== 메뉴 동기화: 음식 카테고리 + 인증 성공 + OCR 텍스트 존재 =====
        if (isVerified && isFoodPlace(place) && ocrText != null && !ocrText.isBlank()) {
            try {
                menuService.addNewMenusFromReceipt(place, ocrText);
            } catch (Exception ignore) {
                // 메뉴 동기화 실패는 사용자 플로우에 영향 주지 않음
            }
        }

        return CreatePlaceReviewResult.of(isVerified, reason);
    }

    @Transactional(readOnly = true)
    public SearchReviewResult searchReviews(SearchReviewCommand command) {
        Slice<Review> reviews = reviewQueryRepository.findAllByLikeCountAndCreatedAtOrderBy(
                command.placeId(),
                command.lastLikeCount(),
                command.lastCreatedAt(),
                command.size(),
                command.sortKey()
        );
        return SearchReviewResult.from(reviews);
    }

    private List<String> saveReviewImages(List<MultipartFile> images, Long reviewId) {
        List<UploadFileCommand.File> files = new ArrayList<>();
        if (images != null) {
            for (MultipartFile image : images) {
                files.add(new UploadFileCommand.File(image, reviewId + "/", FileType.REVIEW));
            }
        }
        if (files.isEmpty()) {
            return List.of();
        }
        UploadFileCommand upload = new UploadFileCommand(files);
        return fileStore.store(upload);
    }

    /** 1차 카테고리가 “음식” 인 경우만 메뉴 동기화 */
    private boolean isFoodPlace(Place place) {
        PlaceSecondCategory second = place.getPlaceSecondCategory();
        if (second == null) return false;

        PlaceFirstCategory first = second.getPlaceFirstCategory();
        if (first == null) return false;

        String firstName = first.getName();
        return "음식".equals(firstName);
    }
}
