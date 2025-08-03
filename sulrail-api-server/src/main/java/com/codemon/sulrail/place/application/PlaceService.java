package com.codemon.sulrail.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.PlaceSecondCategory;
import com.codemon.sulrail.place.persistence.PlaceRepository;
import com.codemon.sulrail.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.place.presentation.response.PlaceCategoryResponse;
import com.codemon.sulrail.place.presentation.response.PlaceDetailResponse;
import com.codemon.sulrail.region.domain.Region;
import com.codemon.sulrail.region.presentation.response.RegionResponse;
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

    public PlaceDetailResult getPlaceDetail(Long placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, placeId.toString()));

        Region region = place.getRegion();
        RegionResponse regionResponse = new RegionResponse(
                region.getSdName(),
                region.getSggName(),
                region.getUmdName(),
                region.getCode()
        );

        PlaceSecondCategory category = place.getPlaceSecondCategory();
        PlaceCategoryResponse categoryResponse = new PlaceCategoryResponse(
                category.getId(),
                category.getName()
        );

        PlaceDetailResponse placeResponse = new PlaceDetailResponse(
                place.getName(),
                null, // 임시값, 리뷰 구현 후 리뷰 이미지 가져 올 예정
                place.getStreetAddress() != null ? place.getStreetAddress() : place.getLotAddress(),
                place.getStartTime() != null ? place.getStartTime().toString() : null,
                place.getEndTime() != null ? place.getEndTime().toString() : null,
                place.getLatitude(),
                place.getLongitude()
        );

        return new PlaceDetailResult(
                regionResponse,
                categoryResponse,
                placeResponse
        );
    }
}
