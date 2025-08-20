package com.codemon.sulrail.feature.place.application;

import com.codemon.sulrail.exception.SulrailException;
import com.codemon.sulrail.exception.code.PlaceErrorCode;
import com.codemon.sulrail.feature.place.application.command.SearchPlaceCommand;
import com.codemon.sulrail.feature.place.application.result.AllFirstCategoryResult;
import com.codemon.sulrail.feature.place.application.result.PlaceDetailResult;
import com.codemon.sulrail.feature.place.application.result.SearchPlaceResult;
import com.codemon.sulrail.feature.place.domain.Menu;
import com.codemon.sulrail.feature.place.domain.Place;
import com.codemon.sulrail.feature.place.domain.PlaceFirstCategory;
import com.codemon.sulrail.feature.place.domain.Review;
import com.codemon.sulrail.feature.place.domain.ReviewImage;
import com.codemon.sulrail.feature.place.persistence.MenuRepository;
import com.codemon.sulrail.feature.place.persistence.PlaceFirstCategoryRepository;
import com.codemon.sulrail.feature.place.persistence.PlaceQueryRepository;
import com.codemon.sulrail.feature.place.persistence.PlaceRepository;
import com.codemon.sulrail.feature.place.persistence.ReviewRepository;

import com.codemon.sulrail.feature.place.persistence.po.SearchPlacePo;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final MenuRepository menuRepository;

    public PlaceDetailResult getPlaceDetail(Long placeId) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new SulrailException(PlaceErrorCode.NOT_FOUND_PLACE_ID, placeId.toString()));

        List<Review> reviews = reviewRepository.findAllByPlaceAndIsDeletedFalse(place);
        List<Menu> menus = menuRepository.findByPlaceIdAndIsDeletedFalseOrderByNameAsc(placeId);
        ReviewImage repImage = placeQueryRepository.findRepresentativeImageEntityByPlaceId(placeId);
        String representativeImageUrl = (repImage != null) ? repImage.getUrl() : null;

        return PlaceDetailResult.of(place, reviews, representativeImageUrl, menus);
    }

    public SearchPlaceResult searchPlaces(SearchPlaceCommand command) {
        log.info(command.toString());
        SearchPlacePo po = placeQueryRepository
                .searchPlaces(command.keyword(), command.firstCategoryId(), command.regionCode(), command.lastRelevanceScore(), command.lastPlaceId(), command.pageSize());

        List<Long> placeIds = po.places().stream()
                .map(SearchPlacePo.PlacePo::placeId)
                .toList();

        List<PlaceRepository.PlaceImageProjection> rows = placeRepository.findRepresentativeImagesByPlaceIds(placeIds);
        Map<Long, String> imageUrlByPlaceId = rows.stream()
                .collect(Collectors.toMap(
                        PlaceRepository.PlaceImageProjection::getPlaceId,
                        PlaceRepository.PlaceImageProjection::getImgUrl,
                        (a, b) -> a
                ));
        List<ReviewRepository.PlaceReviewAggregate> aggs =
                reviewRepository.aggregateByPlaceIds(placeIds);

        Map<Long, int[]> reviewAggByPlaceId = aggs.stream()
                .collect(Collectors.toMap(
                        ReviewRepository.PlaceReviewAggregate::getPlaceId,
                        a -> new int[]{ a.getTotal().intValue(), a.getPositive() == null ? 0 : a.getPositive().intValue() }
                ));

        return SearchPlaceResult.of(po, imageUrlByPlaceId, reviewAggByPlaceId);
    }

    public AllFirstCategoryResult getAllFirstCategories() {
        List<PlaceFirstCategory> categoryList = placeFirstCategoryRepository.findAllByOrderByIdAsc();
        return AllFirstCategoryResult.from(categoryList);
    }
}
