package com.codemon.sulrail.data.remote.dto.mate

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime

data class MateRecruitmentDTO(
    @SerializedName("id")
    val id: Long, // 동행 구인 ID

    @SerializedName("title")
    val title: String, // 동행 구인글 제목

    @SerializedName("startDate")
    val startDate: LocalDateTime,

    @SerializedName("endDate")
    val endDate: LocalDateTime,

    @SerializedName("genderFilter")
    val genderFilter: String, // 성별 필터 ("MALE", "FEMALE", "ALL")

    @SerializedName("isClosed")
    val isClosed: Boolean, // 구인 마감 여부

    @SerializedName("bookmark")
    val bookmark: Boolean // 북마크 여부
)