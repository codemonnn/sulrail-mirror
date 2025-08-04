package com.codemon.sulrail.domain.entity

data class Menu(
    val menuId: Long,
    val placeId: Long,
    val name: String,
    val price: Int?,
    val createdAt: String,
    val updatedAt: String,
    val isDeleted: Boolean = false
)
