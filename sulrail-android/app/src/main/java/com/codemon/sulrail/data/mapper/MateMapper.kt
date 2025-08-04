package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.mate.BookmarkCreateRequest
import com.codemon.sulrail.data.remote.dto.mate.CustomPlan
import com.codemon.sulrail.data.remote.dto.mate.MateCreateRequest
import com.codemon.sulrail.data.remote.dto.mate.MateRecruitment
import com.codemon.sulrail.data.remote.dto.mate.MateRecruitmentDetailResponse
import com.codemon.sulrail.data.remote.dto.mate.MateRecruitmentListRequest
import com.codemon.sulrail.data.remote.dto.mate.MateReviewCreateRequest
import com.codemon.sulrail.data.remote.dto.mate.MateUpdateRequest
import com.codemon.sulrail.data.remote.dto.mate.Member
import com.codemon.sulrail.data.remote.dto.mate.Place
import com.codemon.sulrail.data.remote.dto.mate.PlacePlan
import com.codemon.sulrail.data.remote.dto.mate.Plan
import com.codemon.sulrail.data.remote.dto.mate.Section
import com.codemon.sulrail.data.remote.dto.mate.Train
import com.codemon.sulrail.data.remote.dto.mate.TrainPlan
import com.codemon.sulrail.domain.entity.mate.BookmarkEntity
import com.codemon.sulrail.domain.entity.mate.CustomPlanEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetailEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentListFilterEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummaryEntity
import com.codemon.sulrail.domain.entity.mate.MateReviewEntity
import com.codemon.sulrail.domain.entity.mate.MemberEntity
import com.codemon.sulrail.domain.entity.mate.PlaceEntity
import com.codemon.sulrail.domain.entity.mate.PlacePlanEntity
import com.codemon.sulrail.domain.entity.mate.PlanEntity
import com.codemon.sulrail.domain.entity.mate.SectionEntity
import com.codemon.sulrail.domain.entity.mate.TrainEntity
import com.codemon.sulrail.domain.entity.mate.TrainPlanEntity
import java.text.SimpleDateFormat

object MateMapper {

    fun MateRecruitmentEntity.toCreateDto(): MateCreateRequest =
        MateCreateRequest(
            title = title,
            content = content,
            startPlanId = startPlanId,
            endPlanId = endPlanId,
            maximumPeople = maximumPeople,
            budget = budget,
            genderFilter = genderFilter,
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            style = style
        )

    fun MateRecruitmentEntity.toUpdateDto(): MateUpdateRequest =
        MateUpdateRequest(
            title = title,
            content = content,
            startPlanId = startPlanId,
            endPlanId = endPlanId,
            maximumPeople = maximumPeople,
            budget = budget,
            genderFilter = genderFilter,
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            style = style
        )

    fun BookmarkEntity.toCreateDto(): BookmarkCreateRequest =
        BookmarkCreateRequest(id = id)

    fun MateRecruitment.toEntity(): MateRecruitmentSummaryEntity =
        MateRecruitmentSummaryEntity(
            recruitmentId = id,
            title = title,
            startDate = startDate,
            endDate = endDate,
            genderFilter = genderFilter,
            isClosed = isClosed,
            bookmark = bookmark
        )

    fun MateRecruitmentListFilterEntity.toDto(): MateRecruitmentListRequest =
        MateRecruitmentListRequest(
            start = this.start,
            end = this.end,
            regionCodes = this.regionCodes,
            gender = this.gender,
            minAge = this.minAge,
            maxAge = this.maxAge,
            minBudget = this.minBudget,
            maxBudget = this.maxBudget,
            styles = this.styles,
            isBookmark = this.isBookmark,
            sortKey = this.sortKey,
            lastCreatedAt = this.lastCreatedAt,
            lastDeadline = this.lastDeadline,
            lastLeftSeat = this.lastLeftSeat,
            size = this.size
        )

    fun MateRecruitmentListRequest.toQueryMap(): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd")

        start?.let { map["start"] = dateFormat.format(it) }
        end?.let { map["end"] = dateFormat.format(it) }
        regionCodes?.let { map["regionCode"] = it.joinToString(",") }
        gender?.let { map["gender"] = it }
        minAge?.let { map["minAge"] = it }
        maxAge?.let { map["maxAge"] = it }
        minBudget?.let { map["minBudget"] = it }
        maxBudget?.let { map["maxBudget"] = it }
        styles?.let { map["style"] = it.joinToString(",") }
        isBookmark?.let { map["isBookmark"] = it }
        sortKey?.let { map["sortKey"] = it }
        lastCreatedAt?.let { map["lastCreatedAt"] = it }
        lastDeadline?.let { map["lastDeadline"] = it }
        lastLeftSeat?.let { map["lastLeftSeat"] = it }
        size?.let { map["size"] = it }

        return map
    }

    fun MateRecruitmentDetailResponse.toEntity(): MateRecruitmentDetailEntity =
        MateRecruitmentDetailEntity(
            id = id,
            title = title,
            content = content,
            startDate = startDate,
            endDate = endDate,
            maximumPeople = maximumPeople,
            genderFilter = genderFilter,
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            budget = budget,
            mateStyle = mateStyle,
            isClosed = isClosed,
            createdAt = createdAt,
            updatedAt = updatedAt,
            bookmark = bookmark,
            host = host.toEntity(),
            guests = guests.map { it.toEntity() },
            plans = plans.map { it.toEntity() }
        )

    fun Member.toEntity(): MemberEntity =
        MemberEntity(
            id = id,
            nickname = nickname,
            profile = profile
        )

    fun Plan.toEntity(): PlanEntity =
        PlanEntity(
            planType = planType,
            distance = distance,
            placePlan = placePlan?.toEntity(),
            trainPlan = trainPlan?.toEntity(),
            customPlan = customPlan?.toEntity()
        )

    fun PlacePlan.toEntity(): PlacePlanEntity =
        PlacePlanEntity(
            id = id,
            date = date,
            place = place.toEntity()
        )

    fun Place.toEntity(): PlaceEntity =
        PlaceEntity(
            id = id,
            name = name,
            firstCategory = firstCategory,
            secondCategory = secondCategory,
            address = address,
            startTime = startTime,
            endTime = endTime,
            latitude = latitude,
            longitude = longitude
        )

    fun TrainPlan.toEntity(): TrainPlanEntity =
        TrainPlanEntity(
            id = id,
            date = date,
            train = train.toEntity(),
            departureSection = departureSection.toEntity(),
            arrivalSection = arrivalSection.toEntity()
        )

    fun Train.toEntity(): TrainEntity =
        TrainEntity(
            id = id,
            name = name,
            type = type,
            number = number
        )

    fun Section.toEntity(): SectionEntity =
        SectionEntity(
            stationId = stationId,
            name = name,
            latitude = latitude,
            longitude = longitude,
            departureTime = departureTime
        )

    fun CustomPlan.toEntity(): CustomPlanEntity =
        CustomPlanEntity(
            id = id,
            date = date,
            title = title,
            content = content,
            address = address,
            latitude = latitude,
            longitude = longitude
        )

    fun MateReviewEntity.toDto(): MateReviewCreateRequest =
        MateReviewCreateRequest(
            rating = this.rating,
            comment = this.comment
        )
}