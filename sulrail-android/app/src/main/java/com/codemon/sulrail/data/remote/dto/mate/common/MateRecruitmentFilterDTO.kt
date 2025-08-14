package com.codemon.sulrail.data.remote.dto.mate.common

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime

data class MateRecruitmentFilterDTO(
    @SerializedName("start")
    val start: LocalDate? = null, // 여행 시작일

    @SerializedName("end")
    val end: LocalDate? = null, // 여행 종료일

    @SerializedName("regionCode")
    val regionCodes: List<String>? = null, // 2자리 시/도 또는 5자리 시/군/구 코드

    @SerializedName("gender")
    val gender: String? = null, // 성별 필터

    @SerializedName("minAge")
    val minAge: Short? = null, // 나이 하한 (≥ 18)

    @SerializedName("maxAge")
    val maxAge: Short? = null, // 나이 상한 (≤ 60)

    @SerializedName("minBudget")
    val minBudget: Int? = null, // 최소 경비

    @SerializedName("maxBudget")
    val maxBudget: Int? = null, // 최대 경비

    @SerializedName("styles")
    val styles: List<String>? = null, // 여행 스타일

    @SerializedName("isBookmark")
    val isBookmark: Boolean? = false, // 북마크 여부 (기본값 false)

    @SerializedName("sortKey")
    val sortKey: String? = "DEADLINE_ASC", // 정렬 조건

    @SerializedName("lastCreatedAt")
    val lastCreatedAt: LocalDateTime? = null, // 마지막 글 동행 구인 작성일

    @SerializedName("lastDeadline")
    val lastDeadline: LocalDateTime? = null, // 마지막 글의 여행 시작일

    @SerializedName("lastLeftSeat")
    val lastLeftSeat: Short? = null, // 마지막 글의 빈자리 개수

    @SerializedName("size")
    val size: Int? = 8 // 페이지 크기 (기본값 8)
)