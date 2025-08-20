package com.codemon.sulrail.feature.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.exception.code.ScheduleErrorCode;
import com.codemon.sulrail.infra.file.application.FileStore;
import com.codemon.sulrail.infra.file.application.command.UploadFileCommand;
import com.codemon.sulrail.infra.file.domain.FileType;
import com.codemon.sulrail.feature.member.domain.Member;
import com.codemon.sulrail.feature.member.persistence.MemberRepository;
import com.codemon.sulrail.feature.member.util.VMemberManager;
import com.codemon.sulrail.feature.place.application.command.CreatePlaceReviewCommand;
import com.codemon.sulrail.feature.place.application.command.ReviewRecommendCommand;
import com.codemon.sulrail.feature.place.application.command.ReviewRecommendDeleteCommand;
import com.codemon.sulrail.feature.place.application.command.SearchReviewCommand;
import com.codemon.sulrail.feature.place.application.result.CreatePlaceReviewResult;
import com.codemon.sulrail.feature.place.application.result.ReviewRecommendDeleteResult;
import com.codemon.sulrail.feature.place.application.result.SearchReviewResult;
import com.codemon.sulrail.feature.place.domain.OcrFailReason;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.place.domain.PlaceFirstCategory;
import com.codemon.sulrail.feature.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.feature.place.domain.Review;
import com.codemon.sulrail.feature.place.domain.ReviewImage;
import com.codemon.sulrail.feature.place.domain.ReviewRecommend;
import com.codemon.sulrail.feature.place.persistence.PlaceRepository;
import com.codemon.sulrail.feature.place.persistence.ReviewImageRepository;
import com.codemon.sulrail.feature.place.persistence.ReviewQueryRepository;
import com.codemon.sulrail.feature.place.persistence.ReviewRecommendRepository;
import com.codemon.sulrail.feature.place.persistence.ReviewRepository;
import com.codemon.sulrail.feature.place.util.AddressMatcher;
import com.codemon.sulrail.feature.place.util.VPlaceManager;
import com.codemon.sulrail.feature.schedule.domain.Schedule;
import com.codemon.sulrail.feature.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import com.google.common.primitives.Floats;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.threeten.bp.Duration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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
    private final ReviewRecommendRepository reviewRecommendRepository;

    private final VMemberManager vMemberManager;
    private final EmbeddingModel embeddingModel;
    private final VPlaceManager vPlaceManager;

    public CreatePlaceReviewResult createPlaceReview(CreatePlaceReviewCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member requester = memberRepository.getReferenceById(requesterId);

        Schedule schedule = scheduleRepository
                .findWithOwnerByIdAndIsDeletedFalse(command.scheduleId())
                .orElseThrow(() -> new SulrailException(
                        ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, command.scheduleId().toString()));

        if (!schedule.getOwner().equals(requester)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN_NOT_OWNER);
        }

        Place place = placeRepository.findById(command.placeId())
                .orElseThrow(() -> new SulrailException(
                        PlaceErrorCode.NOT_FOUND_PLACE_ID, command.placeId().toString()));

        MultipartFile receipt = command.receiptImage();

        AddressMatcher.Verification ver = addressMatcher.verify(
                receipt,
                place.getName(),
                place.getStreetAddress(),
                place.getLotAddress(),
                Duration.ofSeconds(10)
        );

        boolean isVerified = ver.verified();
        String ocrText = ver.ocrText();
        OcrFailReason reason = ver.reason();
        Review review = Review.builder()
                .schedule(schedule)
                .place(place)
                .rating(command.rating())
                .content(command.content())
                .isVerified(isVerified)
                .build();

        reviewRepository.save(review);

        List<String> imageUrls = saveReviewImages(command.images(), review.getId());
        for (int i = 0; i < imageUrls.size(); i++) {
            ReviewImage reviewImage = new ReviewImage(review, imageUrls.get(i), (short) (i + 1));
            reviewImageRepository.save(reviewImage);
        }
        if (isVerified && isFoodPlace(place) && ocrText != null && !ocrText.isBlank()) {
            try {
                menuService.addNewMenusFromReceipt(place, ocrText);
            } catch (Exception ignore) {

            }
        }

        // 멤버 및 플레이스 벡터 업데이트
        List<Float> reviewVector = Floats.asList(embeddingModel.embed(command.content()));

        vMemberManager.updateTextVector(requesterId, reviewVector);
        vPlaceManager.updateTextVector(command.placeId(), reviewVector);

        return CreatePlaceReviewResult.of(isVerified, reason);
    }

    @Transactional(readOnly = true)
    public SearchReviewResult searchReviews(SearchReviewCommand command) {
        Slice<Review> slice = reviewQueryRepository.findAllByLikeCountAndCreatedAtOrderBy(
                command.placeId(),
                command.lastLikeCount(),
                command.lastCreatedAt(),
                command.size(),
                command.sortKey()
        );
        List<Review> reviews = slice.getContent();
        if (reviews.isEmpty()) {
            return SearchReviewResult.of(List.of(), slice.hasNext());
        }

        List<Long> reviewIds = reviews.stream().map(Review::getId).toList();

        List<ReviewImage> allImages = reviewImageRepository.findAllByReviewIdsOrderBySequence(reviewIds);

        Map<Long, List<String>> imageMap = allImages.stream()
                .collect(Collectors.groupingBy(ri -> ri.getReview().getId(), Collectors.mapping(ReviewImage::getUrl, Collectors.toList())));

        Long userId = UserPrincipalUtil.getId().orElse(null);
        Set<Long> likedIds = (userId == null)
                ? Collections.emptySet()
                : reviewRecommendRepository.findLikedReviewIds(userId, reviewIds);

        List<SearchReviewResult.ReviewResult> dto = reviews.stream()
                .map(review -> {
                    List<String> urls = imageMap.getOrDefault(review.getId(), List.of());
                    boolean isLiked = likedIds.contains(review.getId());
                    return SearchReviewResult.ReviewResult.of(review,urls, isLiked);
                })
                .toList();

        return SearchReviewResult.of(dto, slice.hasNext());
    }

    @Transactional
    public boolean reviewRecommend(ReviewRecommendCommand command) {
        Long memberId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(memberId);

        Review review = reviewRepository.findById(command.reviewId())
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_REVIEW_ID, command.reviewId().toString()));

        Long authorId = review.getSchedule().getOwner().getId();

        if (authorId.equals(memberId)) {
            throw new SulrailException(PlaceErrorCode.CANNOT_RECOMMEND_OWN_REVIEW);
        }

        ReviewRecommend recommend = reviewRecommendRepository
                .findByReviewAndMember(review, member)
                .orElse(null);

        if (recommend == null) {
            try {
                ReviewRecommend newRecommend = ReviewRecommend.builder()
                        .review(review)
                        .member(member)
                        .build();

                reviewRecommendRepository.saveAndFlush(newRecommend);
                review.incrementLikeCount();
                memberRepository.updateSeolrailSpeed(authorId, 0.1);
                return true;
            } catch (DataIntegrityViolationException e) {
                return true;
            }

        }
        if (Boolean.TRUE.equals(recommend.getIsDeleted())) {
            recommend.activate();
            review.incrementLikeCount();
            memberRepository.updateSeolrailSpeed(authorId, 0.1);
            return true;
        }
        return true;
    }

    @Transactional
    public ReviewRecommendDeleteResult cancel(ReviewRecommendDeleteCommand command) {
        Long memberId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));
        Member member = memberRepository.getReferenceById(memberId);
        Review review = reviewRepository.findById(command.reviewId())
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_REVIEW_ID, command.reviewId().toString()));

        Long authorId = review.getSchedule().getOwner().getId();

        ReviewRecommend recommend = reviewRecommendRepository
                .findByReviewAndMember(review, member)
                .orElse(null);

        if (recommend == null || Boolean.TRUE.equals(recommend.getIsDeleted())) {
            return new ReviewRecommendDeleteResult(true);
        }

        recommend.softDelete();
        review.decrementLikeCountIfPossible();

        memberRepository.updateSeolrailSpeed(authorId, -0.1);

        return new ReviewRecommendDeleteResult(true);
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
