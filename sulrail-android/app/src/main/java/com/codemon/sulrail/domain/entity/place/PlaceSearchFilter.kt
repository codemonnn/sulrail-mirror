package com.codemon.sulrail.domain.entity.place

data class PlaceSearchFilter(
    val keyword: String,
    val firstCategoryId: Long? = null,
    val code: String? = null,
    val size: Short? = null,
    val lastPlaceId: Long? = null
)