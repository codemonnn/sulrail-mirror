package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.mapper.MemberMapper.toEntity
import com.codemon.sulrail.data.remote.dto.place.request.PlaceReviewGetRequestDTO
import com.codemon.sulrail.data.remote.dto.place.request.PlaceSearchRequestDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceCategoryGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceDetailGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceReviewGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.response.PlaceAiRecommendGetResponseDTO
import com.codemon.sulrail.data.remote.dto.place.common.AIRecommendDTO
import com.codemon.sulrail.data.remote.dto.place.common.PlaceDTO
import com.codemon.sulrail.domain.entity.place.PlaceCategory
import com.codemon.sulrail.domain.entity.place.PlaceDetail
import com.codemon.sulrail.domain.entity.place.PlaceMenu
import com.codemon.sulrail.domain.entity.place.PlaceSearchFilter
import com.codemon.sulrail.domain.entity.place.Review
import com.codemon.sulrail.domain.entity.place.ReviewSearchFilter
import com.codemon.sulrail.domain.entity.place.AiRecommendation
import java.time.LocalDate
import java.time.LocalDateTime

object PlaceMapper {

    fun PlaceDetailGetResponseDTO.toEntity(): PlaceDetail {
        return PlaceDetail(
            placeId = place.placeId,
            category = placeCategory.placeFirstCategoryName,
            name = place.name,
            image = place.image,
            streetAddress = place.streetAddress,
            lotAddress = place.lotAddress,
            startTime = place.startTime,
            endTime = place.endTime,
            latitude = place.latitude,
            longitude = place.longitude,
            menus = menus?.map { menu ->
                PlaceMenu(
                    name = menu.name,
                    price = menu.price
                )
            }
        )
    }

    fun PlaceGetResponseDTO.toEntity(): List<PlaceDetail> {
        return places.map { place ->
            PlaceDetail(
                placeId = place.placeId,
                category = place.firstCategory,
                name = place.name,
                image = place.image,
                streetAddress = place.streetAddress,
                lotAddress = place.lotAddress,
                startTime = null,
                endTime = null,
                latitude = place.latitude ?: 0.0,
                longitude = place.longitude ?: 0.0,
                relevanceScore = place.relevanceScore
            )
        }
    }

    fun PlaceSearchFilter.toDTO(): PlaceSearchRequestDTO {
        return PlaceSearchRequestDTO(
            keyword = keyword,
            firstCategoryId = firstCategoryId,
            regionCode = regionCode,
            pageSize = pageSize,
            lastRelevanceScore = lastRelevanceScore,
            lastPlaceId = lastPlaceId
        )
    }

    fun PlaceSearchRequestDTO.toQueryMap(): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()

        keyword.let { map["keyword"] = it }
        firstCategoryId?.let { map["firstCategoryId"] = it }
        regionCode?.let { map["regionCode"] = it }
        pageSize?.let { map["pageSize"] = it }
        lastRelevanceScore?.let { map["lastRelevanceScore"] = it }
        lastPlaceId?.let { map["lastPlaceId"] = it }

        return map
    }

    fun PlaceCategoryGetResponseDTO.toEntity(): List<PlaceCategory> {
        return categories.map { category ->
            PlaceCategory(
                placeCategoryId = category.placeFirstCategoryId,
                name = category.placeFirstCategoryName
            )
        }
    }

    fun ReviewSearchFilter.toDTO(): PlaceReviewGetRequestDTO =
        PlaceReviewGetRequestDTO(
            lastLike = lastLike,
            lastCreatedAt = lastCreatedAt,
            sort = sort
        )

    fun PlaceReviewGetRequestDTO.toQueryMap(): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()

        lastLike?.let { map["lastLike"] = it }
        lastCreatedAt?.let { map["lastCreatedAt"] = it }
        sort?.let { map["sort"] = it }

        return map
    }

    fun PlaceReviewGetResponseDTO.toEntity(): List<Review> {
        return reviews.map { review ->
            Review(
                reviewId = review.reviewId,
                content = review.content,
                rating = review.rating,
                startDate = LocalDate.parse(review.startDate),
                images = review.images,
                isVerified = review.isVerified,
                createdAt = LocalDateTime.parse(review.createdAt),
                likeCount = review.likeCount,
                isLiked = review.isLiked,
                reviewer = review.reviewer.toEntity()
            )
        }
    }
    
    // AI 추천 관련 매핑 함수들
    fun PlaceAiRecommendGetResponseDTO.toEntity(): List<AiRecommendation> {
        return recommends.map { it.toEntity() }
    }
    
    fun AIRecommendDTO.toEntity(): AiRecommendation {
        return AiRecommendation(
            category = category,
            places = places.map { it.toPlaceDetail() }
        )
    }
    
    fun PlaceDTO.toPlaceDetail(): PlaceDetail {
        return PlaceDetail(
            placeId = placeId,
            category = firstCategory,
            name = name,
            image = image,
            streetAddress = streetAddress,
            lotAddress = lotAddress,
            startTime = null,
            endTime = null,
            latitude = latitude ?: 0.0,
            longitude = longitude ?: 0.0,
            relevanceScore = relevanceScore
        )
    }
}