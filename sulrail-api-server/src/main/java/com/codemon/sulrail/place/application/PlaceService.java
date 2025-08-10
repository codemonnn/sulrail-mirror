package com.codemon.sulrail.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.place.application.command.PlaceSearchCommand;
import com.codemon.sulrail.place.application.result.AllFirstCategoryResult;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.application.result.PlaceSearchResult;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.PlaceFirstCategory;
import com.codemon.sulrail.place.domain.Review;
import com.codemon.sulrail.place.domain.ReviewImage;
import com.codemon.sulrail.place.persistence.PlaceFirstCategoryRepository;
import com.codemon.sulrail.place.persistence.PlaceQueryRepository;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.persistence.ReviewRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlaceService {
    private final PlaceRepository placeRepository;
    private final PlaceQueryRepository placeQueryRepository;
    private final PlaceFirstCategoryRepository placeFirstCategoryRepository;
    private final ReviewRepository reviewRepository;

    public PlaceDetailResult getPlaceDetail(Long placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, placeId.toString()));

        List<Review> reviews = reviewRepository.findAllByPlaceAndIsDeletedFalse(place);

        ReviewImage repImage = placeQueryRepository.findRepresentativeImageEntityByPlaceId(placeId);
        String representativeImageUrl = (repImage != null) ? repImage.getUrl() : null;

        return PlaceDetailResult.of(place, reviews, representativeImageUrl);
    }

    public PlaceSearchResult searchPlaces(PlaceSearchCommand command, Pageable pageable) {
        Slice<Place> slice = placeQueryRepository
                .searchPlaces(command.keyword(), command.firstCategoryId(), command.code(), pageable, command.lastPlaceId());

        if (slice.isEmpty()) {
            return PlaceSearchResult.from(slice, null); // image 전부 null
        }

        List<Long> placeIds = slice.getContent().stream()
                .map(Place::getId)
                .toList();

        List<PlaceRepository.PlaceImageProjection> rows =
                placeRepository.findRepresentativeImagesByPlaceIds(placeIds);

        Map<Long, String> imageUrlByPlaceId = rows.stream()
                .collect(Collectors.toMap(
                        PlaceRepository.PlaceImageProjection::getPlaceId,
                        PlaceRepository.PlaceImageProjection::getImgUrl,
                        (a, b) -> a
                ));

        return PlaceSearchResult.from(slice, imageUrlByPlaceId);
    }

    public AllFirstCategoryResult getAllFirstCategories() {
        List<PlaceFirstCategory> categoryList = placeFirstCategoryRepository.findAllByOrderByIdAsc();
        return AllFirstCategoryResult.from(categoryList);
    }
}
