package com.codemon.sulrail.data.mapper

import com.codemon.sulrail.data.mapper.MemberMapper.toEntity
import com.codemon.sulrail.data.remote.dto.mate.common.MateGuestDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.CustomPlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlaceDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlacePlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.PlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.ScheduleDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleDetailResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleAiCreateResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.ScheduleClosestPlanResponseDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlacePlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlacePlanUpdateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.TrainPlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.CustomPlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlanSequenceUpdateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.StationDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.TrainDTO
import com.codemon.sulrail.data.remote.dto.schedule.common.TrainPlanDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleAiCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.response.RegionDTO
import com.codemon.sulrail.domain.entity.mate.MateGuest
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.schedule.BasicRegion
import com.codemon.sulrail.domain.entity.schedule.ClosestSchedule
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleCreate
import com.codemon.sulrail.domain.entity.schedule.ScheduleAiCreate
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.entity.schedule.ScheduleGuest
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleGuestGetRequestDTO
import com.codemon.sulrail.domain.entity.schedule.place.Place
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanUpdate
import com.codemon.sulrail.domain.entity.schedule.plan.TrainPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.CustomPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlanSequenceUpdate
import com.codemon.sulrail.domain.entity.schedule.train.Station
import com.codemon.sulrail.domain.entity.schedule.train.Train
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

object ScheduleMapper {
    fun ScheduleDTO.toEntity(): Schedule =
        Schedule(
            scheduleId = id ?: 0L,
            owner = owner?.toEntity() ?: BasicMember(
                id = 0L,
                nickname = "Unknown",
                profile = null
            ),
            title = title ?: "Unknown Schedule",
            startDate = try { 
                LocalDate.parse(startDate)
            } catch (e: Exception) { 
                LocalDate.now()
            },
            endDate = try { 
                LocalDate.parse(endDate)
            } catch (e: Exception) { 
                LocalDate.now()
            },
            aiCreated = aiCreated ?: false,
            regions = regionNames.map { BasicRegion(regionName = it)},
            createdAt = createdAt?.let { 
                try { LocalDateTime.parse(it) } catch (e: Exception) { null }
            },
            plans = plans?.mapNotNull { 
                try { it.toEntity() } catch (e: Exception) { null }
            } ?: emptyList()
        )

    fun RegionDTO.toEntity(): BasicRegion =
        BasicRegion(
            regionCode = code,
            regionName = name
        )

    fun ScheduleDetailResponseDTO.toEntity(): Schedule =
        Schedule(
            scheduleId = id,
            owner = owner.toEntity(),
            title = title,
            startDate = try { 
                LocalDate.parse(startDate)
            } catch (e: Exception) { 
                LocalDate.now()
            },
            endDate = try { 
                LocalDate.parse(endDate)
            } catch (e: Exception) { 
                LocalDate.now()
            },
            aiCreated = aiCreated,
            regions = regions.map { it.toEntity() },
            createdAt = null, // ScheduleDetailResponseDTO에는 createdAt 필드가 없음
            plans = plans.mapNotNull { 
                try { it.toEntity() } catch (e: Exception) { null }
            }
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

    fun PlacePlanDTO.toEntity(index: Int, distance: Double): Plan.PlacePlan =
        Plan.PlacePlan(
            id = id ?: 0L,
            date = try { 
                LocalDate.parse(date)
            } catch (e: Exception) { 
                LocalDate.now()
            },
            index = index,
            startTime = try {
                startTime?.let { LocalTime.parse(it) }
            } catch (e: Exception) {
                null
            },
            distance = distance,
            place = place?.toEntity() ?: Place(
                placeId = 0L,
                name = "Unknown Place",
                firstCategory = "Unknown",
                secondCategory = "Unknown",
                streetAddress = "",
                lotAddress = "",
                latitude = 0.0,
                longitude = 0.0
            )
        )

    fun TrainPlanDTO.toEntity(index: Int, distance: Double): Plan.TrainPlan =
        Plan.TrainPlan(
            id = id ?: 0L,
            date = try {
                // TrainPlan의 date는 departureTime에서 추출
                departureTime?.let { 
                    LocalDateTime.parse(it).toLocalDate()
                } ?: LocalDate.now()
            } catch (e: Exception) {
                LocalDate.now()
            },
            index = index,
            distance = distance,
            trainType = trainType ?: "Unknown",
            departureStation = departureStation?.toEntity() ?: Station(
                stationId = 0L,
                name = "Unknown Station",
                latitude = 0.0,
                longitude = 0.0
            ),
            arrivalStation = arrivalStation?.toEntity() ?: Station(
                stationId = 0L,
                name = "Unknown Station",
                latitude = 0.0,
                longitude = 0.0
            ),
            departureTime = try {
                departureTime?.let { LocalDateTime.parse(it) } ?: LocalDateTime.now()
            } catch (e: Exception) {
                LocalDateTime.now()
            },
            arrivalTime = try {
                arrivalTime?.let { LocalDateTime.parse(it) } ?: LocalDateTime.now()
            } catch (e: Exception) {
                LocalDateTime.now()
            }
        )

    fun CustomPlanDTO.toEntity(index: Int, distance: Double): Plan.CustomPlan =
        Plan.CustomPlan(
            id = id ?: 0L,
            date = try { 
                date?.let { LocalDate.parse(it) } ?: LocalDate.now()
            } catch (e: Exception) { 
                LocalDate.now()
            },
            index = index,
            startTime = try {
                startTime?.let { LocalTime.parse(it) }
            } catch (e: Exception) {
                null
            },
            distance = distance,
            title = title ?: "Unknown Custom Plan",
            content = content ?: "",
            address = address ?: "",
            latitude = latitude ?: 0.0,
            longitude = longitude ?: 0.0
        )

    fun PlanDTO.toEntity(): Plan {
        return when(planType) {
            "PLACE" -> placePlan?.toEntity(index, distance) ?: Plan.PlacePlan(
                id = 0L,
                date = LocalDate.now(),
                index = 0,
                startTime = null,
                distance = null,
                place = Place(
                    placeId = 0L,
                    name = "Unknown Place",
                    firstCategory = "Unknown",
                    secondCategory = "Unknown",
                    streetAddress = "",
                    lotAddress = "",
                    latitude = 0.0,
                    longitude = 0.0
                )
            )
            "TRAIN" -> trainPlan?.toEntity(index, distance) ?: Plan.TrainPlan(
                id = 0L,
                index = 0,
                distance = null,
                trainType = "Unknown",
                departureStation = Station(
                    stationId = 0L,
                    name = "Unknown Station",
                    latitude = 0.0,
                    longitude = 0.0
                ),
                arrivalStation = Station(
                    stationId = 0L,
                    name = "Unknown Station",
                    latitude = 0.0,
                    longitude = 0.0
                ),
                departureTime = LocalDateTime.now(),
                arrivalTime = LocalDateTime.now()
            )
            "CUSTOM" -> customPlan?.toEntity(index, distance) ?: Plan.CustomPlan(
                id = 0L,
                date = LocalDate.now(),
                index = 0,
                startTime = null,
                distance = null,
                title = "Unknown Custom Plan",
                content = "",
                address = "Unknown Address",
                latitude = 0.0,
                longitude = 0.0
            )
            else -> Plan.CustomPlan(
                id = 0L,
                date = LocalDate.now(),
                index = 0,
                startTime = null,
                distance = null,
                title = "Unknown Plan",
                content = "",
                address = "Unknown Address",
                latitude = 0.0,
                longitude = 0.0
            )
        }
    }

    fun PlaceDTO.toEntity(): Place =
        Place(
            placeId = id ?: 0L,
            name = name ?: "Unknown Place",
            firstCategory = firstCategory ?: "Unknown",
            secondCategory = secondCategory ?: "Unknown",
            streetAddress = streetAddress ?: "",
            lotAddress = lotAddress ?: "",
            latitude = latitude ?: 0.0,
            longitude = longitude ?: 0.0
        )

    fun TrainDTO.toEntity(): Train =
        Train(
            id = id ?: 0L,
            name = name ?: "Unknown Train",
            type = type ?: "Unknown",
            number = number ?: "000"
        )

    fun StationDTO.toEntity(): Station =
        Station(
            stationId = stationId ?: 0L,
            name = name ?: "Unknown Station",
            latitude = latitude ?: 0.0,
            longitude = longitude ?: 0.0
        )

    fun MateGuestDTO.toEntity(): MateGuest =
        MateGuest(
            mateId = id ?: 0L,
            title = title ?: "Unknown Mate Title",
            plans = plans?.mapNotNull {
                try { it.toEntity() } catch (e: Exception) { null }
            } ?: emptyList()
        )

    fun ScheduleClosestPlanResponseDTO.toEntity(): ClosestSchedule? {
        return plan?.let { 
            ClosestSchedule(
                plan = it.toEntity()
            )
        }
    }

    // Entity to DTO 변환 함수들
    fun ScheduleCreate.toDTO(): ScheduleCreateRequestDTO =
        ScheduleCreateRequestDTO(
            title = title,
            startDate = startDate,
            endDate = endDate,
        )

    fun PlacePlanCreate.toDTO(): PlacePlanCreateRequestDTO =
        PlacePlanCreateRequestDTO(
            scheduleId = scheduleId,
            placeId = placeId,
            date = date.toString(),
            startTime = startTime
        )

    fun PlacePlanUpdate.toDTO(): PlacePlanUpdateRequestDTO =
        PlacePlanUpdateRequestDTO(
            planId = planId,
            startTime = startTime?.toString()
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
            date = date.toString(),
            startTime = startTime?.toString(),
            title = title,
            content = content,
            address = address
        )

    fun PlanSequenceUpdate.toDTO(): PlanSequenceUpdateRequestDTO =
        PlanSequenceUpdateRequestDTO(
            planId = planId,
            anchorPlanId = anchorPlanId,
            direction = direction
        )

    fun ScheduleAiCreate.toDTO(): ScheduleAiCreateRequestDTO =
        ScheduleAiCreateRequestDTO(
            title = title,
            start = startDate.toString(),
            end = endDate.toString(),
            codes = regionCodes,
            travelTheme = selectedTheme,
            companionType = companionType,
            scheduleStyle = scheduleStyle
        )

}