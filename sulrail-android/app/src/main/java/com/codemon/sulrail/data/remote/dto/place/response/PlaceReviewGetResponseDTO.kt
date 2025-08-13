package com.codemon.sulrail.data.remote.dto.place.response

import com.codemon.sulrail.data.remote.dto.place.common.ReviewDTO

data class PlaceReviewGetResponseDTO(
    val success: Boolean,
    val reviews: List<ReviewDTO>
)