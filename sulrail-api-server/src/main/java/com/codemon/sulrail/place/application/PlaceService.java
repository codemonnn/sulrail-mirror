package com.codemon.sulrail.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.presentation.response.PlaceDetailResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlaceService {
    private final PlaceRepository placeRepository;

    public PlaceDetailResponse getPlaceDetail(Long placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, placeId.toString()));

        PlaceDetailResponse.Region region = new PlaceDetailResponse.Region(
                place.getRegion().getSdName(),
                place.getRegion().getSggName(),
                place.getRegion().getUmdName(),
                place.getRegion().getCode()
        );

        PlaceSecondCategory category = place.getPlaceSecondCategory();
        PlaceDetailResponse.PlaceCategory placeCategory = new PlaceDetailResponse.PlaceCategory(
                category.getId(),
                category.getName()
        );

        PlaceDetailResponse.Place placeInfo = new PlaceDetailResponse.Place(
                place.getName(),
                null, // 리뷰 구현 후 대표이미지로 변경
                place.getStreetAddress() != null ? place.getStreetAddress() : place.getLotAddress(),
                place.getStartTime() != null ? place.getStartTime().toString() : null,
                place.getEndTime() != null ? place.getEndTime().toString() : null,
                place.getLatitude(),
                place.getLongitude()
        );

        PlaceDetailResponse.Result result = new PlaceDetailResponse.Result(
                region,
                placeCategory,
                placeInfo
        );

        return new PlaceDetailResponse(true, result);
    }
}
