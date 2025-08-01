package com.codemon.sulrail.domain.entity

data class Place(
    val placeId: Long,
    val regionId: Long,
    val placeSecondCategoryId: Long,
    val name: String,
    val streetAddress: String?,
    val lotAddress: String?,
    val startTime: String?,
    val endTime: String?,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: String,
    val updatedAt: String
)
