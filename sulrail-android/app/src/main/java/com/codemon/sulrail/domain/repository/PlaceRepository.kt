package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.place.PlaceCategory
import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.entity.place.PlaceSearchFilter
import com.codemon.sulrail.domain.entity.place.Review
import com.codemon.sulrail.domain.entity.place.ReviewSearchFilter

interface PlaceRepository {
    suspend fun getPlaceDetail(placeId: Long): Result<PlaceDetail>
    suspend fun getPlaces(filter: PlaceSearchFilter): Result<List<PlaceDetail>>
    suspend fun getPlaceCategories(): Result<List<PlaceCategory>>
    suspend fun getPlaceReviews(filter: ReviewSearchFilter): Result<List<Review>>
    suspend fun recommendReview(reviewId: Long): Result<Unit>
    suspend fun deleteRecommendReview(reviewId: Long): Result<Unit>
}