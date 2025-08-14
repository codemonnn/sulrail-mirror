package com.codemon.sulrail.data.remote.dto.mate.common

import com.google.gson.annotations.SerializedName

data class MateRecruitmentDTO(
    @SerializedName("id")
    val id: Long, // 동행 구인 ID

    @SerializedName("title")
    val title: String, // 동행 구인글 제목

    @SerializedName("startDate")
    val startDate: String,

    @SerializedName("endDate")
    val endDate: String,

    @SerializedName("genderFilter")
    val genderFilter: String, // 성별 필터 ("MALE", "FEMALE", "ALL")

    @SerializedName("isClosed")
    val isClosed: Boolean, // 구인 마감 여부

    @SerializedName("bookmark")
    val bookmark: Boolean, // 북마크 여부

    @SerializedName("createdAt")
    val createdAt: String, // 동행 구인 글 작성 일시

    @SerializedName("leftSeat")
    val leftSeat: Short // 동행 구인 글의 빈자리 수
)