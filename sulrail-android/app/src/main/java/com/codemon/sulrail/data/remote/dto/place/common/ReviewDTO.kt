package com.codemon.sulrail.data.remote.dto.place.common

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.google.gson.annotations.SerializedName

data class ReviewDTO(

    @SerializedName("id")
    val reviewId: Long,

    @SerializedName("content")
    val content: String,

    @SerializedName("rating")
    val rating: Short,

    @SerializedName("startDate")
    val startDate: String,

    @SerializedName("images")
    val images: List<String>,

    @SerializedName("isVerified")
    val isVerified: Boolean,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("likeCount")
    val likeCount: Int,

    @SerializedName("isLiked")
    val isLiked: Boolean,

    @SerializedName("reviewer")
    val reviewer: MemberDTO
)