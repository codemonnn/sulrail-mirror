package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.remote.dto.mate.BookmarkCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.CustomPlan
import com.codemon.sulrail.data.remote.dto.mate.MateCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.MateRecruitmentDTO
import com.codemon.sulrail.data.remote.dto.mate.MateRecruitmentDetailResponse
import com.codemon.sulrail.data.remote.dto.mate.MateRecruitmentFilterDTO
import com.codemon.sulrail.data.remote.dto.mate.MateReviewCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.MateUpdateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.Member
import com.codemon.sulrail.data.remote.dto.mate.Place
import com.codemon.sulrail.data.remote.dto.mate.PlacePlan
import com.codemon.sulrail.data.remote.dto.mate.Section
import com.codemon.sulrail.data.remote.dto.mate.Train
import com.codemon.sulrail.data.remote.dto.mate.TrainPlan
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary
import com.codemon.sulrail.domain.entity.mate.MateReview
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import com.codemon.sulrail.domain.entity.plan.Plan

object MateMapper {

    // 도메인 MateRecruitmentDetail → 생성용 DTO (MateCreateRequest) 변환
    fun MateRecruitmentDetail.toMateRecruitmentCreateDTO(): MateCreateRequestDTO {
        val sId = startPlanId ?: throw IllegalStateException("startPlanId must not be null when creating DTO")
        val eId = endPlanId ?: throw IllegalStateException("endPlanId must not be null when creating DTO")

        return MateCreateRequestDTO(
            title = title,
            content = content,
            startPlanId = sId,
            endPlanId = eId,
            maximumPeople = maximumPeople,
            budget = budget,
            genderFilter = genderFilter.name,
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            style = style?.name
        )
    }

    // 도메인 MateRecruitmentDetail → 수정용 DTO (MateUpdateRequest) 변환
    fun MateRecruitmentDetail.toMateRecruitmentUpdateDTO(): MateUpdateRequestDTO {
        val sId = startPlanId ?: throw IllegalStateException("startPlanId must not be null when updating DTO")
        val eId = endPlanId ?: throw IllegalStateException("endPlanId must not be null when updating DTO")

        return MateUpdateRequestDTO(
            title = title,
            content = content,
            startPlanId = sId,
            endPlanId = eId,
            maximumPeople = maximumPeople,
            budget = budget,
            genderFilter = genderFilter.name,
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            style = style?.name
        )
    }

    // Bookmark Entity → BookmarkCreateRequest DTO 변환
    fun MateRecruitmentSummary.toBookmarkCreateRequestDto(): BookmarkCreateRequestDTO =
        BookmarkCreateRequestDTO(id = mateRecruitmentId)

    // DTO (API Response) MateRecruitment (목록용 DTO) → 도메인 MateRecruitmentSummary 변환
    fun MateRecruitmentDTO.toEntity(): MateRecruitmentSummary =
        MateRecruitmentSummary(
            mateRecruitmentId = id,
            title = title,
            startDate = startDate,
            endDate = endDate,
            genderFilter = GenderFilter.valueOf(genderFilter),
            isClosed = isClosed,
            bookmark = bookmark
        )

    // MateRecruitmentListFilterEntity → DTO(MateRecruitmentListRequest) 변환
    fun MateRecruitmentFilter.toDto(): MateRecruitmentFilterDTO =
        MateRecruitmentFilterDTO(
            start = start,
            end = end,
            regionCodes = regionCodes,
            gender = gender?.name,
            minAge = minAge,
            maxAge = maxAge,
            minBudget = minBudget,
            maxBudget = maxBudget,
            styles = styles?.map { it.name },
            isBookmark = isBookmark,
            sortKey = sortKey.name,
            lastCreatedAt = lastCreatedAt,
            lastDeadline = lastDeadline,
            lastLeftSeat = lastLeftSeat,
            size = size
        )

    fun MateRecruitmentFilterDTO.toQueryMap(): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()

        start?.let { map["start"] = it.toString() }
        end?.let { map["end"] = it.toString() }

        regionCodes?.let { map["regionCode"] = it.joinToString(",") }

        gender?.let { map["gender"] = it }

        minAge?.let { map["minAge"] = it }
        maxAge?.let { map["maxAge"] = it }

        minBudget?.let { map["minBudget"] = it }
        maxBudget?.let { map["maxBudget"] = it }

        styles?.let { map["style"] = it.joinToString(",") }

        isBookmark?.let { map["isBookmark"] = it }

        sortKey?.let { map["sortKey"] = it }

        lastCreatedAt?.let { map["lastCreatedAt"] = it.toString() }
        lastDeadline?.let { map["lastDeadline"] = it.toString() }
        lastLeftSeat?.let { map["lastLeftSeat"] = it }

        size?.let { map["size"] = it }

        return map
    }


    // 상세 응답 DTO → 도메인 MateRecruitmentDetail 변환
    fun MateRecruitmentDetailResponse.toEntity(): MateRecruitmentDetail =
        MateRecruitmentDetail(
            mateRecruitmentId = id,
            title = title,
            content = content,
            startDate = startDate,
            endDate = endDate,
            maximumPeople = maximumPeople,
            genderFilter = GenderFilter.valueOf(genderFilter),
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            budget = budget,
            style = style?.let { TravelStyle.valueOf(it) },
            isClosed = isClosed,
            createdAt = createdAt,
            updatedAt = updatedAt,
            bookmark = bookmark,
            host = host.toEntity(),
            guests = guests.map { it.toEntity() },
            plans = plans.map { it.toEntity() }
        )

    fun Member.toEntity(): com.codemon.sulrail.domain.entity.member.mate.Member =
        com.codemon.sulrail.domain.entity.member.mate.Member(
            id = id,
            nickname = nickname,
            profile = profile
        )

    fun PlacePlan.toEntity(): Plan.PlacePlan =
        Plan.PlacePlan(
            id = id,
            date = date,
            place = place.toEntity()
        )

    fun TrainPlan.toEntity(): Plan.TrainPlan =
        Plan.TrainPlan(
            id = id,
            date = date,
            train = train.toEntity(),
            departureSection = departureSection.toEntity(),
            arrivalSection = arrivalSection.toEntity()
        )

    fun CustomPlan.toEntity(): Plan.CustomPlan =
        Plan.CustomPlan(
            id = id,
            date = date,
            title = title,
            content = content,
            address = address,
            latitude = latitude,
            longitude = longitude
        )

    fun com.codemon.sulrail.data.remote.dto.mate.Plan.toEntity(): com.codemon.sulrail.domain.entity.plan.Plan {
        return when(planType) {
            "PLACE" -> placePlan?.toEntity()
                ?: throw IllegalArgumentException("PlacePlan is null")
            "TRAIN" -> trainPlan?.toEntity()
                ?: throw IllegalArgumentException("TrainPlan is null")
            "CUSTOM" -> customPlan?.toEntity()
                ?: throw IllegalArgumentException("CustomPlan is null")
            else -> throw IllegalArgumentException("Unknown planType: $planType")
        }
    }

    fun Place.toEntity(): com.codemon.sulrail.domain.entity.place.Place =
        com.codemon.sulrail.domain.entity.place.Place(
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

    fun Train.toEntity(): com.codemon.sulrail.domain.entity.train.Train =
        com.codemon.sulrail.domain.entity.train.Train(
            id = id,
            name = name,
            type = type,
            number = number
        )

    fun Section.toEntity(): com.codemon.sulrail.domain.entity.train.Section =
        com.codemon.sulrail.domain.entity.train.Section(
            stationId = stationId,
            name = name,
            latitude = latitude,
            longitude = longitude,
            departureTime = departureTime
        )

    fun MateReview.toDto(): MateReviewCreateRequestDTO =
        MateReviewCreateRequestDTO(
            rating = rating,
            comment = comment
        )
}
