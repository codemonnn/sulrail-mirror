package com.codemon.sulrail.data.remote.dto.mate.response

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.google.gson.annotations.SerializedName

data class MateRecruitmentDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("id")
    val mateRecruitmentId: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("image")
    val image: String,

    @SerializedName("startDate")
    val startDate: String,

    @SerializedName("endDate")
    val endDate: String,

    @SerializedName("maximumPeople")
    val maxPeople: Short? = null,

    @SerializedName("genderFilter")
    val genderFilter: String,

    @SerializedName("minimumAgeFilter")
    val minimumAgeFilter: Short,

    @SerializedName("maximumAgeFilter")
    val maximumAgeFilter: Short,

    @SerializedName("budget")
    val budget: Int? = null,

    @SerializedName("mateStyle")
    val trvelStyle: String? = null, // 여행 스타일

    @SerializedName("isClosed")
    val isClosed: Boolean,

    @SerializedName("isApplied")
    val isApplied: Boolean,

    @SerializedName("createdAt")
    val createdAt: String,

    @SerializedName("updatedAt")
    val updatedAt: String,

    @SerializedName("bookmark")
    val bookmark: Boolean,

    @SerializedName("host")
    val host: MemberDTO,

    @SerializedName("guests")
    val guests: List<MemberDTO>,

    @SerializedName("regionNames")
    val regionNames: List<String>
)