package com.codemon.sulrail.domain.entity.place

data class PlaceSearchFilter(
    val keyword: String,
    val firstCategoryId: Long?,
    val regionCode: String?,
    val pageSize: Int?,
    val lastRelevanceScore: Double?,
    val lastPlaceId: Long?
)