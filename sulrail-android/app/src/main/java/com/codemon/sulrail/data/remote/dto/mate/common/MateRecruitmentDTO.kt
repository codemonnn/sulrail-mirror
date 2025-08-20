package com.codemon.sulrail.data.remote.dto.mate.common

import com.google.gson.annotations.SerializedName

data class MateRecruitmentDTO(
    @SerializedName("id")
    val mateRecruitmentId: Long, // 동행 구인 ID

    @SerializedName("title")
    val title: String, // 동행 구인글 제목

    @SerializedName("image")
    val image: String, // 동행 구인 글 이미지

    @SerializedName("startDate")
    val startDate: String, // 동행의 시작 일시

    @SerializedName("endDate")
    val endDate: String, // 동행의 종료 일시

    @SerializedName("genderFilter")
    val genderFilter: String, // 성별 필터 ("MALE", "FEMALE", "ALL")

    @SerializedName("isClosed")
    val isClosed: Boolean? = null, // 구인 마감 여부

    @SerializedName("bookmark")
    val bookmark: Boolean, // 북마크 여부

    @SerializedName("createdAt")
    val createdAt: String? = null, // 동행 구인 글 작성 일시

    @SerializedName("maxPeople")
    val maxPeople: Short, // 동행 구인 글의 최대 인원

    @SerializedName("leftSeat")
    val leftSeat: Short, // 동행 구인 글의 빈자리 수

    @SerializedName("regionNames")
    val regionNames: List<String>? = null // 동행 하는 지역들
)