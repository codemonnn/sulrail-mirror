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
import com.codemon.sulrail.place.application.command.PlaceSearchCommand;
import com.codemon.sulrail.place.application.result.AllFirstCategoryResult;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.application.result.PlaceSearchResult;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.PlaceFirstCategory;
import com.codemon.sulrail.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.place.domain.Review;
import com.codemon.sulrail.place.domain.ReviewImage;
import com.codemon.sulrail.place.persistence.PlaceFirstCategoryRepository;
import com.codemon.sulrail.place.persistence.PlaceQueryRepository;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.persistence.ReviewImageRepository;
import com.codemon.sulrail.place.persistence.ReviewRepository;
import com.codemon.sulrail.schedule.domain.Schedule;
import com.codemon.sulrail.schedule.persistence.ScheduleRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlaceService {
    private final PlaceRepository placeRepository;
    private final PlaceQueryRepository placeQueryRepository;
    private final MemberRepository memberRepository;
    private final ReviewRepository reviewRepository;
    private final PlaceFirstCategoryRepository placeFirstCategoryRepository;
    private final ScheduleRepository scheduleRepository;
    private final ReviewImageRepository reviewImageRepository;
    private final FileStore fileStore;

    public PlaceDetailResult getPlaceDetail(Long placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, placeId.toString()));
        PlaceSecondCategory second = place.getPlaceSecondCategory();
        PlaceFirstCategory first = second.getPlaceFirstCategory();
        PlaceDetailResult result = PlaceDetailResult.of(place.getRegion(), place,first,second);

        return result;
    }

    public PlaceSearchResult searchPlaces(PlaceSearchCommand command, Pageable pageable) {
        Slice<Place> slice = placeQueryRepository.searchPlaces(command.keyword(), command.firstCategoryId(), command.code(), pageable, command.lastPlaceId());

        return PlaceSearchResult.from(slice);
    }
    
    @Transactional
    public void createPlaceReview(CreatePlaceReviewCommand command) {
        Long requesterId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member requester = memberRepository.getReferenceById(requesterId);
        Schedule schedule = scheduleRepository.findWithOwnerByIdAndIsDeletedFalse(command.scheduleId())
                .orElseThrow(() -> new SulrailException(ScheduleErrorCode.NOT_FOUND_SCHEDULE_ID, command.scheduleId().toString()));
        if (schedule.getOwner().equals(requester)) {
            throw new SulrailException(ScheduleErrorCode.FORBIDDEN_NOT_OWNER);
        }

        Place place = placeRepository.findById(command.placeId())
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, command.placeId().toString()));

        // TODO: 이미 리뷰를 등록한 적 있는지 확인

        // TODO: 영수증 사진 OCR 후 인증 처리
        Review review = Review.builder()
                .schedule(schedule)
                .place(place)
                .rating(command.rating())
                .content(command.content())
                .isVerified(false)
                .build();

        reviewRepository.save(review);

        List<String> imageUrls = saveReviewImages(command.images(), review.getId());
        for (int i = 0; i < imageUrls.size(); i++) {
            ReviewImage reviewImage = new ReviewImage(review, imageUrls.get(i), (short) (i + 1));
            reviewImageRepository.save(reviewImage);
        }
    }

    public AllFirstCategoryResult getAllFirstCategories() {
        List<PlaceFirstCategory> categoryList = placeFirstCategoryRepository.findAllByOrderByIdAsc();
        return AllFirstCategoryResult.from(categoryList);
    }

    private List<String> saveReviewImages(List<MultipartFile> images, Long reviewId) {
        List<UploadFileCommand.File> files = new ArrayList<>();
        for (MultipartFile image : images) {
            files.add(new UploadFileCommand.File(image, reviewId.toString() + "/", FileType.REVIEW));
        }
        UploadFileCommand command = new UploadFileCommand(files);

        return fileStore.store(command);
    }
}
