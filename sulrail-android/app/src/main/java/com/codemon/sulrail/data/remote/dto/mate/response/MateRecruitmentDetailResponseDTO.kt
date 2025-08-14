package com.codemon.sulrail.data.remote.dto.mate.response

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.google.gson.annotations.SerializedName

data class MateRecruitmentDetailResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("startDate")
    val startDate: String,

    @SerializedName("endDate")
    val endDate: String,

    @SerializedName("maximumPeople")
    val maximumPeople: Short? = null,

    @SerializedName("genderFilter")
    val genderFilter: String, // "MALE", "FEMALE", "ANY"

    @SerializedName("minimumAgeFilter")
    val minimumAgeFilter: Short, // 20 이상

    @SerializedName("maximumAgeFilter")
    val maximumAgeFilter: Short, // 60 이하

    @SerializedName("budget")
    val budget: Int? = null,

    @SerializedName("mateStyle")
    val style: String? = null, // 여행 스타일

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
    val guests: List<MemberDTO> = emptyList(),

    @SerializedName("plans")
    val plans: List<PlanDTO>? = null,

    @SerializedName("regionNames")
    val regionNames: List<String> = emptyList()
)