package com.codemon.sulrail.data.remote.dto.mate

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
    val startDate: String, // yyyy-MM-dd

    @SerializedName("endDate")
    val endDate: String, // yyyy-MM-dd

    @SerializedName("maximumPeople")
    val maximumPeople: Int? = null,

    @SerializedName("genderFilter")
    val genderFilter: String, // "MALE", "FEMALE", "ALL"

    @SerializedName("minimumAgeFilter")
    val minimumAgeFilter: Int, // 20 이상

    @SerializedName("maximumAgeFilter")
    val maximumAgeFilter: Int, // 60 이하

    @SerializedName("budget")
    val budget: Int? = null,

    @SerializedName("mateStyle")
    val mateStyle: String?, // 여행 스타일, nullable 가능

    @SerializedName("isClosed")
    val isClosed: Boolean,

    @SerializedName("createdAt")
    val createdAt: String, // (2025-08-18)

    @SerializedName("updatedAt")
    val updatedAt: String, // (2025-08-18)

    @SerializedName("bookmark")
    val bookmark: Boolean,

    @SerializedName("host")
    val host: Member,

    @SerializedName("guests")
    val guests: List<Member> = emptyList(),

    @SerializedName("plans")
    val plans: List<Plan> = emptyList()
)

data class Member(
    @SerializedName("id")
    val id: Long,

    @SerializedName("nickname")
    val nickname: String,

    @SerializedName("profile")
    val profile: String
)

data class Plan(
    @SerializedName("planType")
    val planType: String,

    @SerializedName("distance")
    val distance: Double,

    @SerializedName("placePlan")
    val placePlan: PlacePlan? = null,

    @SerializedName("trainPlan")
    val trainPlan: TrainPlan? = null,

    @SerializedName("customPlan")
    val customPlan: CustomPlan? = null
)

data class PlacePlan(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: String, // ISO8601 DateTime

    @SerializedName("place")
    val place: Place
)

data class Place(
    @SerializedName("id")
    val id: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("firstCategory")
    val firstCategory: String,

    @SerializedName("secondCategory")
    val secondCategory: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("startTime")
    val startTime: String,

    @SerializedName("endTime")
    val endTime: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double
)

data class TrainPlan(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: String, // ISO8601 DateTime

    @SerializedName("train")
    val train: Train,

    @SerializedName("departureSection")
    val departureSection: Section,

    @SerializedName("arrivalSection")
    val arrivalSection: Section
)

data class Train(
    @SerializedName("id")
    val id: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("type")
    val type: String,

    @SerializedName("number")
    val number: String
)

data class Section(
    @SerializedName("stationId")
    val stationId: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double,

    @SerializedName("departureTime")
    val departureTime: String // 시간 (HH:mm:ss 예상)
)

data class CustomPlan(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: String, // ISO8601 DateTime

    @SerializedName("title")
    val title: String,

    @SerializedName("content")
    val content: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double
)
