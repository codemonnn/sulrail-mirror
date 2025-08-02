package com.codemon.sulrail.domain.entity.composite

data class AiRecommendedCourse(
    val id: String,
    val title: String,
    val route: String,
    val duration: String,
    val description: String?,
    val isHot: Boolean = false,
    val isNew: Boolean = false,
    val imageUrl: String? = null
)