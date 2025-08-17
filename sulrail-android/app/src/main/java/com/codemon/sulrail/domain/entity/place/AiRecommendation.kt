package com.codemon.sulrail.domain.entity.place

/**
 * AI 추천 장소 그룹 (카테고리별로 그룹화된 장소들)
 */
data class AiRecommendation(
    val category: String,
    val places: List<PlaceDetail>
)