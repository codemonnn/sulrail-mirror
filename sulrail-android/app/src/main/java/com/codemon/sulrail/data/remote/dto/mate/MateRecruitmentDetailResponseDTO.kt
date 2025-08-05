package com.codemon.sulrail.data.remote.dto.mate

import com.codemon.sulrail.data.remote.dto.member.MemberDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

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
    val startDate: LocalDateTime,

    @SerializedName("endDate")
    val endDate: LocalDateTime,

    @SerializedName("maximumPeople")
    val maximumPeople: Short? = null,

    @SerializedName("genderFilter")
    val genderFilter: String, // "MALE", "FEMALE", "ALL"

    @SerializedName("minimumAgeFilter")
    val minimumAgeFilter: Short, // 20 이상

    @SerializedName("maximumAgeFilter")
    val maximumAgeFilter: Short, // 60 이하

    @SerializedName("budget")
    val budget: Int? = null,

    @SerializedName("style")
    val style: String? = null, // 여행 스타일

    @SerializedName("isClosed")
    val isClosed: Boolean,

    @SerializedName("createdAt")
    val createdAt: LocalDateTime,

    @SerializedName("updatedAt")
    val updatedAt: LocalDateTime,

    @SerializedName("bookmark")
    val bookmark: Boolean,

    @SerializedName("host")
    val host: MemberDTO,

    @SerializedName("guests")
    val guests: List<MemberDTO> = emptyList(),

    @SerializedName("plans")
    val plans: List<PlanDTO> = emptyList()
)