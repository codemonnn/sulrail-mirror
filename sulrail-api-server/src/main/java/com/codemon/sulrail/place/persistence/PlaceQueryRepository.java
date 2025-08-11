package com.codemon.sulrail.place.persistence;

import com.codemon.sulrail.place.domain.Place;
import com.codemon.sulrail.place.domain.QPlace;
import com.codemon.sulrail.place.domain.QPlaceSecondCategory;
import com.codemon.sulrail.place.domain.QPlaceFirstCategory;

import com.codemon.sulrail.place.domain.QReview;
import com.codemon.sulrail.place.domain.QReviewImage;
import com.codemon.sulrail.place.domain.QReviewRecomend;
import com.codemon.sulrail.place.domain.ReviewImage;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
public class PlaceQueryRepository {
    private final JPAQueryFactory queryFactory;

    public Slice<Place> searchPlaces(
            String keyword,
            Long firstCategoryId,
            String code,
            Pageable pageable,
            Long lastPlaceId
    ) {
        QPlace place = QPlace.place;
        QPlaceSecondCategory sc = QPlaceSecondCategory.placeSecondCategory;
        QPlaceFirstCategory fc = QPlaceFirstCategory.placeFirstCategory;

        BooleanBuilder builder = new BooleanBuilder();
        builder.and(keywordLike(keyword, place, sc, fc));
        builder.and(firstCategoryEqual(firstCategoryId, fc));
        builder.and(codeStartsWith(code, place));
        if (lastPlaceId != null) {
            builder.and(place.id.lt(lastPlaceId));
        }

        List<Place> places = queryFactory
                .selectFrom(place)
                .join(place.placeSecondCategory, sc)
                .join(sc.placeFirstCategory, fc)
                .where(builder)
                .orderBy(
                        new CaseBuilder()
                                .when(sc.name.contains(keyword)).then(3)
                                .when(fc.name.contains(keyword)).then(2)
                                .when(place.name.contains(keyword)).then(1)
                                .otherwise(0)
                                .desc(),
                        place.id.desc()
                )
                .limit(pageable.getPageSize() + 1)
                .fetch();

        boolean hasNext = places.size() > pageable.getPageSize();
        if (hasNext) {
            places.remove(pageable.getPageSize());
        }

        return new SliceImpl<>(places, pageable, hasNext);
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

    private BooleanExpression keywordLike(String keyword, QPlace place, QPlaceSecondCategory sc, QPlaceFirstCategory fc) {
        if (keyword == null || keyword.isBlank()) return null;
        return place.name.contains(keyword)
                .or(sc.name.contains(keyword))
                .or(fc.name.contains(keyword));
    }

    private BooleanExpression firstCategoryEqual(Long firstCategoryId, QPlaceFirstCategory fc) {
        return firstCategoryId == null ? null : fc.id.eq(firstCategoryId);
    }

    private BooleanExpression codeStartsWith(String code, QPlace place) {
        return (code == null || code.isBlank()) ? null : place.region.code.startsWith(code);
    }
}
