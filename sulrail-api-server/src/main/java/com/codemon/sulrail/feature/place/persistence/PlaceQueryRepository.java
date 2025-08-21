package com.codemon.sulrail.feature.place.persistence;

import com.codemon.sulrail.feature.place.domain.ReviewImage;
import com.codemon.sulrail.feature.place.persistence.po.SearchPlacePo;
import com.codemon.sulrail.feature.place.domain.QPlaceWithMetadata;
import com.codemon.sulrail.feature.place.domain.QReview;
import com.codemon.sulrail.feature.place.domain.QReviewImage;

import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlaceQueryRepository {
    private final JPAQueryFactory queryFactory;

    public SearchPlacePo searchPlaces(
            String keyword,
            Long firstCategoryId,
            String regionCode,
            Double lastRelevanceScore,
            Long lastPlaceId,
            Integer pageSize
    ) {
        QPlaceWithMetadata placeWithMetadata = QPlaceWithMetadata.placeWithMetadata;

        NumberExpression<Double> relevanceScoreExpression = relevanceScore(keyword);

        List<SearchPlacePo.PlacePo> places = queryFactory
                .select(Projections.constructor(
                        SearchPlacePo.PlacePo.class,
                        relevanceScoreExpression.as("relevanceScore"),
                        placeWithMetadata.placeId,
                        placeWithMetadata.firstCategoryId,
                        placeWithMetadata.firstCategoryName,
                        placeWithMetadata.secondCategoryId,
                        placeWithMetadata.secondCategoryName,
                        placeWithMetadata.placeName,
                        placeWithMetadata.startTime,
                        placeWithMetadata.lotAddress,
                        placeWithMetadata.streetAddress,
                        placeWithMetadata.latitude,
                        placeWithMetadata.longitude
                ))
                .from(placeWithMetadata)
                .where(
                        relevanceScoreExpression.gt(0),
                        cursor(lastRelevanceScore, lastPlaceId, relevanceScoreExpression),
                        firstCategoryEqual(firstCategoryId),
                        regionCodeStartWith(regionCode)
                )
                .orderBy(
                        relevanceScoreExpression.desc(),
                        placeWithMetadata.placeId.asc()
                )
                .limit(pageSize + 1)
                .fetch();

        boolean hasNext = places.size() > pageSize;
        if (hasNext) {
            places.removeLast();
        }

        return new SearchPlacePo(places, hasNext);
    }

    public ReviewImage findRepresentativeImageEntityByPlaceId(Long placeId) {
        QReview review = QReview.review;
        QReviewImage reviewImage = QReviewImage.reviewImage;

        return queryFactory
                .select(reviewImage)
                .from(review)
                .join(reviewImage).on(
                        reviewImage.review.id.eq(review.id)
                                .and(reviewImage.isDeleted.isFalse())
                )
                .where(
                        review.place.id.eq(placeId)
                                .and(review.isDeleted.isFalse())
                )
                .orderBy(
                        review.likeCount.coalesce(0).desc(),
                        review.createdAt.desc(),
                        reviewImage.sequence.asc(),
                        reviewImage.id.asc()
                )
                .limit(1)
                .fetchOne();
    }

    private NumberExpression<Double> relevanceScore(String keyword) {
        QPlaceWithMetadata placeWithMetadata = QPlaceWithMetadata.placeWithMetadata;

        return Expressions.numberTemplate(
                Double.class,
                "function('matchPlace', {0})",
                keyword
        );
    }

    private BooleanExpression cursor(Double lastRelevanceScore, Long lastPlaceId, NumberExpression<Double> relevanceScoreExpression) {
        QPlaceWithMetadata place = QPlaceWithMetadata.placeWithMetadata;

        return relevanceScoreExpression.lt(lastRelevanceScore)
                        .or(relevanceScoreExpression.eq(lastRelevanceScore).and(place.placeId.gt(lastPlaceId))
                );
    }

    private BooleanExpression firstCategoryEqual(Long firstCategoryId) {
        QPlaceWithMetadata place = QPlaceWithMetadata.placeWithMetadata;

        return firstCategoryId == null ? null : place.firstCategoryId.eq(firstCategoryId);
    }

    private BooleanExpression regionCodeStartWith(String regionCode) {
        QPlaceWithMetadata place = QPlaceWithMetadata.placeWithMetadata;

        return (regionCode == null || regionCode.isBlank())
                ? null
                : place.regionCode.startsWith(regionCode);
    }
}
