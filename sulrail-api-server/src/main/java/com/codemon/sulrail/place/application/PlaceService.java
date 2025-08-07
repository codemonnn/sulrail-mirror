package com.codemon.sulrail.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.AuthErrorCode;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.member.domain.Member;
import com.codemon.sulrail.member.persistence.MemberRepository;
import com.codemon.sulrail.place.application.command.CreatePlaceReviewCommand;
import com.codemon.sulrail.place.application.command.PlaceSearchCommand;
import com.codemon.sulrail.place.application.result.AllFirstCategoryResult;
import com.codemon.sulrail.place.application.result.CreatePlaceReviewResult;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.application.result.PlaceSearchResult;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.PlaceFirstCategory;
import com.codemon.sulrail.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.place.domain.Review;
import com.codemon.sulrail.place.persistence.PlaceFirstCategoryRepository;
import com.codemon.sulrail.place.persistence.PlaceQueryRepository;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.persistence.ReviewRepository;
import com.codemon.sulrail.security.util.UserPrincipalUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public CreatePlaceReviewResult createPlaceReview(Long placeId, CreatePlaceReviewCommand command) {
        Long userId = UserPrincipalUtil.getId()
                .orElseThrow(() -> new SulrailException(AuthErrorCode.UNAUTHORIZED_USER_PRINCIPAL));

        Member member = memberRepository.getReferenceById(userId);
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, placeId.toString()));

        Review review = Review.builder()
                .reviewer(member)
                .place(place)
                .rating(command.rating())
                .content(command.content())
                .build();
        reviewRepository.save(review);
        return new CreatePlaceReviewResult(true);

    }

    public AllFirstCategoryResult getAllFirstCategories() {
        List<PlaceFirstCategory> categoryList = placeFirstCategoryRepository.findAllByOrderByIdAsc();
        return AllFirstCategoryResult.from(categoryList);
    }
}
