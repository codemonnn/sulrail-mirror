package com.codemon.sulrail.domain.entity.mate

data class MateRecruitmentDetailEntity(
    val id: Long,
    val title: String,
    val content: String,
    val startDate: String, // yyyy-MM-dd
    val endDate: String, // yyyy-MM-dd
    val maximumPeople: Int?,
    val genderFilter: String, // "MALE", "FEMALE", "ALL"
    val minimumAgeFilter: Int,
    val maximumAgeFilter: Int,
    val budget: Int?,
    val mateStyle: String?,
    val isClosed: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val bookmark: Boolean,
    val host: MemberEntity,
    val guests: List<MemberEntity>,
    val plans: List<PlanEntity>
)

data class MemberEntity(
    val id: Long,
    val nickname: String,
    val profile: String
)

data class PlanEntity(
    val planType: String,
    val distance: Double,
    val placePlan: PlacePlanEntity?,
    val trainPlan: TrainPlanEntity?,
    val customPlan: CustomPlanEntity?
)

data class PlacePlanEntity(
    val id: Long,
    val date: String,
    val place: PlaceEntity
)

data class PlaceEntity(
    val id: Long,
    val name: String,
    val firstCategory: String,
    val secondCategory: String,
    val address: String,
    val startTime: String,
    val endTime: String,
    val latitude: Double,
    val longitude: Double
)

data class TrainPlanEntity(
    val id: Long,
    val date: String,
    val train: TrainEntity,
    val departureSection: SectionEntity,
    val arrivalSection: SectionEntity
)

data class TrainEntity(
    val id: Long,
    val name: String,
    val type: String,
    val number: String
)

data class SectionEntity(
    val stationId: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val departureTime: String
)

data class CustomPlanEntity(
    val id: Long,
    val date: String,
    val title: String,
    val content: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)