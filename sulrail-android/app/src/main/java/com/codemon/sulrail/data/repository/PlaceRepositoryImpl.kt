package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.mapper.PlaceMapper.toDTO
import com.codemon.sulrail.data.mapper.PlaceMapper.toEntity
import com.codemon.sulrail.data.mapper.PlaceMapper.toQueryMap
import com.codemon.sulrail.data.remote.api.PlaceApi
import com.codemon.sulrail.domain.entity.place.PlaceCategory
import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.entity.place.PlaceSearchFilter
import com.codemon.sulrail.domain.entity.place.Review
import com.codemon.sulrail.domain.entity.place.ReviewSearchFilter
import com.codemon.sulrail.domain.entity.place.AiRecommendation
import com.codemon.sulrail.domain.repository.PlaceRepository
import java.time.LocalDate
import javax.inject.Inject

class PlaceRepositoryImpl @Inject constructor(
    private val placeApi: PlaceApi
) : PlaceRepository{

    override suspend fun getPlaceDetail(placeId: Long): Result<PlaceDetail> {
        return try {
            val response = placeApi.getPlaceDetail(placeId)
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch place detail"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPlaces(filter: PlaceSearchFilter): Result<List<PlaceDetail>> {
        return try {
            val dto = filter.toDTO()
            val request = dto.toQueryMap()
            val response = placeApi.getPlaces(request)
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch place list"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPlaceCategories(): Result<List<PlaceCategory>> {
        return try {
            val response = placeApi.getPlaceCategories()
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch place categories"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPlaceReviews(filter: ReviewSearchFilter): Result<List<Review>> {
        return try {
            val dto = filter.toDTO()
            val request = dto.toQueryMap()
            val response = placeApi.getPlaceReviews(filter.placeId, request)
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch reviews"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recommendReview(reviewId: Long): Result<Unit> {
        return try {
            val response = placeApi.recommendReview(reviewId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("리뷰에 추천에 실패했습니다."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteRecommendReview(reviewId: Long): Result<Unit> {
        return try {
            val response = placeApi.deleteRecommendReview(reviewId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("리뷰에 추천 취소에 실패했습니다."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAiRecommendPlaces(scheduleId: Long, date: LocalDate): Result<List<AiRecommendation>> {
        return try {
            val response = placeApi.getAiRecommendPlaces(
                scheduleId = scheduleId,
                date = date.toString()
            )
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("AI 추천 장소를 가져오는데 실패했습니다."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}