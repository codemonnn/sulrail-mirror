package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.mapper.MemberMapper.toEntity
import com.codemon.sulrail.data.remote.dto.mate.request.MateCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.common.MateRecruitmentDTO
import com.codemon.sulrail.data.remote.dto.mate.response.MateRecruitmentDetailResponse
import com.codemon.sulrail.data.remote.dto.mate.common.MateRecruitmentFilterDTO
import com.codemon.sulrail.data.remote.dto.mate.common.MateReviewDTO
import com.codemon.sulrail.data.remote.dto.mate.request.MateReviewCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.request.MateUpdateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.response.MateDashBoardResponseDTO
import com.codemon.sulrail.data.util.parseToLocalDateTime
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateDashBoard
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentCreate
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitment
import com.codemon.sulrail.domain.entity.mate.MateReview
import com.codemon.sulrail.domain.entity.mate.MateReviewCreate
import com.codemon.sulrail.domain.entity.mate.TravelStyle
import java.time.LocalDate
import java.time.LocalDateTime

object MateMapper {

    fun MateRecruitmentCreate.toMateRecruitmentCreateDTO(): MateCreateRequestDTO {
        return MateCreateRequestDTO(
            title = title,
            content = content,
            startPlanId = startPlanId,
            endPlanId = endPlanId,
            maximumPeople = maximumPeople,
            budget = budget,
            genderFilter = genderFilter?.name ?: GenderFilter.ANY.name,
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            style = style?.name
        )
    }

    fun MateRecruitmentDetail.toMateRecruitmentUpdateDTO(): MateUpdateRequestDTO {
        val sId = startPlanId
            ?: throw IllegalStateException("startPlanId must not be null when updating DTO")
        val eId =
            endPlanId ?: throw IllegalStateException("endPlanId must not be null when updating DTO")

        return MateUpdateRequestDTO(
            title = title,
            content = content,
            startPlanId = sId,
            endPlanId = eId,
            maximumPeople = maxPeople,
            budget = budget,
            genderFilter = genderFilter.name,
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            style = travelStyle?.name
        )
    }

    fun MateRecruitmentDTO.toEntity(): MateRecruitment =
        MateRecruitment(
            mateRecruitmentId = mateRecruitmentId,
            title = title,
            image = image,
            startDate = parseToLocalDateTime(startDate),
            endDate = parseToLocalDateTime(endDate),
            genderFilter = GenderFilter.valueOf(genderFilter),
            isClosed = isClosed,
            bookmark = bookmark,
            createdAt = createdAt?.let { LocalDateTime.parse(it) } ?: null,
            maxPeople = maxPeople,
            leftSeat = leftSeat,
            regionNames = regionNames
        )

    fun MateRecruitmentSearchFilter.toDto(): MateRecruitmentFilterDTO =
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
            mateRecruitmentId = mateRecruitmentId,
            title = title,
            content = content,
            image = image,
            startDate = LocalDate.parse(startDate.substring(0, 10)),
            endDate = LocalDate.parse(endDate.substring(0, 10)),
            maxPeople = maxPeople,
            genderFilter = GenderFilter.valueOf(genderFilter),
            minimumAgeFilter = minimumAgeFilter,
            maximumAgeFilter = maximumAgeFilter,
            budget = budget,
            travelStyle = travelStyle?.let { TravelStyle.valueOf(it) },
            isClosed = isClosed,
            isApplied = isApplied,
            createdAt = LocalDateTime.parse(createdAt),
            updatedAt = LocalDateTime.parse(updatedAt),
            bookmark = bookmark,
            host = host.toEntity(),
            guests = guests.map { it.toEntity() },
            regionNames = regionNames
        )

    fun MateReviewCreate.toDTO(): MateReviewCreateRequestDTO =
        MateReviewCreateRequestDTO(
            mateRecruitmentId = mateRecruitmentId,
            mateReview = mateReview.map { it.toDTO() }
        )

    private fun MateReview.toDTO(): MateReviewDTO =
        MateReviewDTO(
            userId = userId,
            rating = rating,
            comment = comment
        )

    fun MateDashBoardResponseDTO.toEntity(): MateDashBoard =
        MateDashBoard(
            totalHostCount = totalHostCount,
            totalGuestCount = totalGuestCount,
            applyChatCount = applyChatCount,
            closestDeadlineMates = closestDeadlineMates.map { it.toEntity() },
            closestPostedMates = closestPostedMates.map { it.toEntity() }
        )
}
