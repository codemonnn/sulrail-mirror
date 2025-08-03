package com.codemon.sulrail.data.remote.dto.mate

import com.google.gson.annotations.SerializedName

data class MateRecruitment(
    @SerializedName("id")
    val id: Long, // 동행 구인 ID

    @SerializedName("title")
    val title: String, // 동행 구인글 제목

    @SerializedName("startDate")
    val startDate: String, // 여행 시작일 (yyyy-MM-dd 포맷)

    @SerializedName("endDate")
    val endDate: String, // 여행 종료일 (yyyy-MM-dd 포맷)

    @SerializedName("genderFilter")
    val genderFilter: String, // 성별 필터 ("MALE", "FEMALE", "ALL")

    @SerializedName("isClosed")
    val isClosed: Boolean, // 구인 마감 여부

    @SerializedName("bookmark")
    val bookmark: Boolean // 북마크 여부
)