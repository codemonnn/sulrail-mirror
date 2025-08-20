package com.codemon.sulrail.domain.entity.place

data class PlaceDetail(
    val placeId: Long,
    val category: String,
    val name: String,
    val image: String?,
    val streetAddress: String?,
    val lotAddress: String?,
    val startTime: String?,
    val endTime: String?,
    val latitude: Double,
    val longitude: Double,
    val relevanceScore: Double = 0.0,
    val menus: List<PlaceMenu>? = null
)