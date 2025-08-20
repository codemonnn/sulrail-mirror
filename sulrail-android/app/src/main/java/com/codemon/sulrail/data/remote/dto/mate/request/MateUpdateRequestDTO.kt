package com.codemon.sulrail.data.remote.dto.mate.request

import com.google.gson.annotations.SerializedName

data class MateUpdateRequestDTO(
    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("startPlanId")
    val startPlanId: Long,

    @SerializedName("endPlanId")
    val endPlanId: Long,

    @SerializedName("maximumPeople")
    val maximumPeople: Short? = null,

    @SerializedName("budget")
    val budget: Int? = null,

    @SerializedName("genderFilter")
    val genderFilter: String, // "MALE", "FEMALE", "ALL"

    @SerializedName("minimumAgeFilter")
    val minimumAgeFilter: Short? = null,

    @SerializedName("maximumAgeFilter")
    val maximumAgeFilter: Short? = null,

    @SerializedName("style")
    val style: String? = null // "RELAXED", "ACTIVE", "CULTURAL", "FOODIE"
)