package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.mapper.MemberMapper.toEntity
import com.codemon.sulrail.data.remote.dto.schedule.CustomPlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.PlaceDTO
import com.codemon.sulrail.data.remote.dto.schedule.PlacePlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.PlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.ScheduleDTO
import com.codemon.sulrail.data.remote.dto.schedule.ScheduleRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.SectionDTO
import com.codemon.sulrail.data.remote.dto.schedule.TrainDTO
import com.codemon.sulrail.data.remote.dto.schedule.TrainPlanDTO
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.entity.schedule.place.Place
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.entity.schedule.train.Section
import com.codemon.sulrail.domain.entity.schedule.train.Train

object ScheduleMapper {
    fun ScheduleDTO.toEntity(): Schedule =
        Schedule(
            scheduleId = id,
            owner = owner.toEntity(),
            title = title,
            startDate = startDate,
            endDate = endDate,
            aiCreated = aiCreated,
            sdNames = sdNames,
            plans = plans.map { it.toEntity() }
        )

    fun ScheduleSearchFilter.toDTO(): ScheduleRequestDTO =
        ScheduleRequestDTO(
            start = start,
            end = end,
            sortKey = sortKey.name,
            lastCreatedAt = lastCreatedAt,
            lastEndDate = lastEndDate,
            size = size
        )

    fun ScheduleRequestDTO.toQueryMap(): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()

        start?.let { map["start"] = it.toString() }
        end?.let { map["end"] = it.toString() }
        sortKey?.let { map["sortKey"] = it }
        lastCreatedAt?.let { map["lastCreatedAt"] = it.toString() }
        lastEndDate?.let { map["lastEndDate"] = it.toString() }
        size?.let { map["size"] = it }

        return map
    }

    fun PlacePlanDTO.toEntity(): Plan.PlacePlan =
        Plan.PlacePlan(
            id = id,
            date = date,
            place = place.toEntity()
        )

    fun TrainPlanDTO.toEntity(): Plan.TrainPlan =
        Plan.TrainPlan(
            id = id,
            date = date,
            train = train.toEntity(),
            departureSection = departureSection.toEntity(),
            arrivalSection = arrivalSection.toEntity()
        )

    fun CustomPlanDTO.toEntity(): Plan.CustomPlan =
        Plan.CustomPlan(
            id = id,
            date = date,
            title = title,
            content = content,
            address = address,
            latitude = latitude,
            longitude = longitude
        )

    fun PlanDTO.toEntity(): Plan {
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

    fun PlaceDTO.toEntity(): Place =
        Place(
            placeId = id,
            name = name,
            firstCategory = firstCategory,
            secondCategory = secondCategory,
            address = address,
            startTime = startTime,
            endTime = endTime,
            latitude = latitude,
            longitude = longitude
        )

    fun TrainDTO.toEntity(): Train =
        Train(
            id = id,
            name = name,
            type = type,
            number = number
        )

    fun SectionDTO.toEntity(): Section =
        Section(
            stationId = stationId,
            name = name,
            latitude = latitude,
            longitude = longitude,
            departureTime = departureTime
        )
}