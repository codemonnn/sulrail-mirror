package com.codemon.sulrail.data.remote.dto.mate

import com.google.gson.annotations.SerializedName
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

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
    val date: LocalDateTime,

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
    val startTime: LocalTime,

    @SerializedName("endTime")
    val endTime: LocalTime,

    @SerializedName("latitude")
    val latitude: Double,

    @SerializedName("longitude")
    val longitude: Double
)

data class TrainPlan(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: LocalDateTime,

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
    val departureTime: LocalTime
)

data class CustomPlan(
    @SerializedName("id")
    val id: Long,

    @SerializedName("date")
    val date: LocalDateTime,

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
