package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.mapper.MemberMapper.toEntity
import com.codemon.sulrail.data.remote.dto.schedule.common.CustomPlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlaceDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlacePlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.ScheduleDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlacePlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.TrainPlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.CustomPlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.StationDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.TrainDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.TrainPlanDTO
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.entity.schedule.place.Place
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.TrainPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.CustomPlanCreate
import com.codemon.sulrail.domain.entity.schedule.train.Station
import com.codemon.sulrail.domain.entity.schedule.train.Train

object ScheduleMapper {
    fun ScheduleDTO.toEntity(): Schedule =
        Schedule(
            scheduleId = id,
            owner = owner.toEntity(),
            title = title,
            startDate = java.time.LocalDate.parse(startDate),
            endDate = java.time.LocalDate.parse(endDate),
            aiCreated = aiCreated,
            regionNames = this@toEntity.regionNames,
            createdAt = createdAt?.let { java.time.LocalDateTime.parse(it) },
            plans = plans?.map { it.toEntity() }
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
            startTime = startTime,
            place = place.toEntity()
        )

    fun TrainPlanDTO.toEntity(): Plan.TrainPlan =
        Plan.TrainPlan(
            id = id,
            trainType = trainType,
            departureStation = departureStation.toEntity(),
            arrivalStation = arrivalStation.toEntity(),
            departureTime = departureTime,
            arrivalTime = arrivalTime
        )

    fun CustomPlanDTO.toEntity(): Plan.CustomPlan =
        Plan.CustomPlan(
            id = id,
            date = date,
            startTime = startTime,
            title = title,
            content = content ?: "",
            address = address,
            latitude = latitude ?: 0.0,
            longitude = longitude ?: 0.0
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
            streetAddress = streetAddress ?: "",
            lotAddress = lotAddress ?: "",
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

    fun StationDTO.toEntity(): Station =
        Station(
            stationId = stationId,
            name = name,
            latitude = latitude,
            longitude = longitude
        )

    // Entity to DTO 변환 함수들
    fun PlacePlanCreate.toDTO(): PlacePlanCreateRequestDTO =
        PlacePlanCreateRequestDTO(
            scheduleId = scheduleId,
            placeId = placeId,
            date = date,
            time = time
        )

    fun TrainPlanCreate.toDTO(): TrainPlanCreateRequestDTO =
        TrainPlanCreateRequestDTO(
            scheduleId = scheduleId,
            trainType = trainType,
            startStationId = startStationId,
            endStationId = endStationId,
            departTime = departTime,
            arriveTime = arriveTime
        )

    fun CustomPlanCreate.toDTO(): CustomPlanCreateRequestDTO =
        CustomPlanCreateRequestDTO(
            scheduleId = scheduleId,
            date = date,
            startTime = startTime,
            title = title,
            content = content,
            address = address
        )
}