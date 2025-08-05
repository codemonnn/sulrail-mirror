package com.codemon.sulrail.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.application.result.PlaceSearchResult;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.place.persistence.PlaceQueryRepository;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.presentation.response.PlaceDetailResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlaceService {
    private final PlaceRepository placeRepository;
    private final PlaceQueryRepository placeQueryRepository;

    public PlaceDetailResult getPlaceDetail(Long placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, placeId.toString()));

        PlaceDetailResult result = PlaceDetailResult.of(place.getRegion(), place, place.getPlaceSecondCategory());

        return result;
    }

    public PlaceSearchResult searchPlaces(String keyword, Long firstCategoryId, String code, Pageable pageable, Long lastPlaceId) {
        if (keyword == null || keyword.isBlank()) {
            throw new SulrailException(PlaceErrorCode.BAD_REQUEST_EMPTY_KEYWORD, null);
        }

        Slice<Place> slice = placeQueryRepository.searchPlaces(keyword, firstCategoryId, code, pageable, lastPlaceId);

        if (slice.isEmpty()) {
            throw new SulrailException(PlaceErrorCode.NOT_FOUND_SEARCH_RESULT, keyword);
        }
        return PlaceSearchResult.from(slice);
    }
}
