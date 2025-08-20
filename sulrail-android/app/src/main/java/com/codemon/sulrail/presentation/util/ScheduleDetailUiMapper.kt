package com.codemon.sulrail.presentation.util

import android.util.Log
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleItemType
import com.codemon.sulrail.presentation.ui.screen.schedule.TrainInfo
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val TAG = "ScheduleDetailUiMapper"

/**
 * Presentation Layer UI Mapper
 * Domain Entity를 UI Model로 변환하는 역할
 * (Data Layer의 DTO → Entity 변환과는 다른 역할)
 */
object ScheduleDetailUiMapper {

    fun mapScheduleToItems(schedule: Schedule): List<ScheduleDetailItem> {
        val scheduleItems = mutableListOf<ScheduleDetailItem>()
        
        schedule.plans?.forEachIndexed { listIndex, plan ->
            try {
                val item = when (plan) {
                    is Plan.PlacePlan -> {
                        mapPlacePlan(plan, schedule.startDate)
                    }
                    is Plan.TrainPlan -> {
                        mapTrainPlan(plan, schedule.startDate)
                    }
                    is Plan.CustomPlan -> {
                        mapCustomPlan(plan, schedule.startDate)
                    }
                }
                scheduleItems.add(item)
            } catch (e: Exception) {
                // 오류가 발생한 plan은 건너뛰고 계속 진행
            }
        }

        scheduleItems.forEach { item ->
            Log.d(TAG, "최종 아이템: title=${item.title}, sequence=${item.sequence}, dayIndex=${item.dayIndex}")
        }
        
        return scheduleItems
    }

    private fun mapPlacePlan(plan: Plan.PlacePlan, startDate: LocalDate): ScheduleDetailItem {
        Log.d(TAG, "mapPlacePlan: 장소 플랜 -> $plan")
        val placeType = mapPlaceCategory(plan.place.firstCategory)

        val uniqueId = if (plan.id == 0L) {
            "${plan.place.placeId}_${plan.index}_place".hashCode().toLong()
        } else {
            plan. id
        }
        Log.d(TAG, "mapPlacePlan: PlacePlan ID매핑 - 서버 plan.id: ${plan.id} → UI item.id: ${uniqueId}")
        return ScheduleDetailItem(
            id = uniqueId,
            type = placeType,
            title = plan.place.name,
            subtitle = "${plan.place.firstCategory} · ${plan.place.secondCategory}",
            address = plan.place.streetAddress,
            time = plan.startTime?.toString(),
            sequence = plan.index,
            dayIndex = calculateDayIndex(startDate, plan.date),
            latitude = plan.place.latitude,
            longitude = plan.place.longitude,
            isCompleted = false
        )
    }

    private fun mapTrainPlan(plan: Plan.TrainPlan, startDate: LocalDate): ScheduleDetailItem {
        Log.d(TAG, "mapTrainPlan: 기차 플랜 -> $plan")

        val uniqueId = if (plan.id == 0L) {
            "${plan.departureStation.stationId}_${plan.arrivalStation.stationId}_${plan.index}_train".hashCode().toLong()
        } else {
            plan.id
        }
        Log.d(TAG, "mapTrainPlan: TrainPlan ID매핑 - 서버 plan.id: ${plan.id} → UI item.id: ${uniqueId}")
        return ScheduleDetailItem(
            id = uniqueId,
            type = ScheduleItemType.TRAIN,
            title = "${plan.departureStation.name}-${plan.arrivalStation.name}",
            subtitle = plan.trainType,
            time = plan.startTime?.toString() ?: try {
                plan.departureTime.toLocalTime().toString()
            } catch (e: Exception) {
                ""
            },
            sequence = plan.index,
            dayIndex = calculateDayIndex(startDate, plan.date),
            trainInfo = TrainInfo(
                trainNumber = plan.trainType,
                departureTime = try {
                    plan.departureTime.toLocalTime().toString()
                } catch (e: Exception) {
                    "Unknown"
                },
                arrivalTime = try {
                    plan.arrivalTime.toLocalTime().toString()
                } catch (e: Exception) {
                    "Unknown"
                },
                duration = try {
                    "${java.time.Duration.between(plan.departureTime, plan.arrivalTime).toMinutes()}분"
                } catch (e: Exception) {
                    "Unknown"
                },
                trainType = plan.trainType
            ),
            isCompleted = false
        )
    }

    private fun mapCustomPlan(plan: Plan.CustomPlan, startDate: LocalDate): ScheduleDetailItem {
        Log.d(TAG, "mapCustomPlan: 커스텀 플랜 -> $plan")

        val uniqueId = if (plan.id == 0L) {
            "${plan.title}_${plan.latitude}_${plan.longitude}_${plan.index}_custom".hashCode().toLong()
        } else {
            plan.id
        }
        Log.d(TAG, "mapCustomPlan: CustomPlan ID매핑 - 서버 plan.id: ${plan.id} → UI item.id: ${uniqueId}")
        return ScheduleDetailItem(
            id = uniqueId,
            type = ScheduleItemType.CUSTOM,
            title = plan.title,
            subtitle = "나만의 장소",
            address = plan.address,
            description = plan.content,
            time = plan.startTime?.toString(),
            sequence = plan.index,
            dayIndex = calculateDayIndex(startDate, plan.date),
            latitude = plan.latitude,
            longitude = plan.longitude,
            isCompleted = false
        )
    }

    private fun mapPlaceCategory(category: String): ScheduleItemType {
        return when (category.lowercase()) {
            "명소" -> ScheduleItemType.ATTRACTION
            "가게" -> ScheduleItemType.SHOP
            "음식점" -> ScheduleItemType.RESTAURANT
            "축제" -> ScheduleItemType.FESTIVAL
            "숙소" -> ScheduleItemType.ACCOMMODATION
            "시장" -> ScheduleItemType.MARKET
            else -> ScheduleItemType.ATTRACTION // 기본값
        }
    }

    private fun calculateDayIndex(startDate: LocalDate, planDate: LocalDate): Int {
        return ChronoUnit.DAYS.between(startDate, planDate).toInt()
    }

    fun calculateTotalDays(startDate: LocalDate, endDate: LocalDate): Int {
        return (ChronoUnit.DAYS.between(startDate, endDate) + 1).toInt()
    }

    /**
     * 동행 플랜을 ScheduleDetailItem으로 변환
     * @param plan 변환할 플랜
     * @param mateTitle 동행자 제목 (구분용)
     */
    fun convertPlanToScheduleDetailItem(
        plan: Plan,
        mateTitle: String
    ): ScheduleDetailItem? {
        return try {
            when (plan) {
                is Plan.PlacePlan -> {
                    val uniqueId = if (plan.id == 0L) {
                        "${plan.place.placeId}_${plan.index}_companion_${mateTitle.hashCode()}".hashCode().toLong()
                    } else {
                        plan.id
                    }

                    ScheduleDetailItem(
                        id = uniqueId,
                        title = plan.place.name,
                        subtitle = mateTitle, // 동행자 제목을 subtitle에 표시
                        type = mapPlaceCategory(plan.place.firstCategory),
                        time = plan.startTime?.toString()?.substring(0, 5), // HH:mm 형식
                        description = "${plan.place.firstCategory} · ${plan.place.secondCategory}",
                        address = plan.place.streetAddress ?: plan.place.lotAddress,
                        latitude = plan.place.latitude,
                        longitude = plan.place.longitude,
                        sequence = plan.index,
                        isCompleted = false,
                        dayIndex = 0 // 동행 플랜은 현재 선택된 날짜에 해당
                    )
                }
                is Plan.TrainPlan -> {
                    val uniqueId = if (plan.id == 0L) {
                        "${plan.departureStation.stationId}_${plan.arrivalStation.stationId}_${plan.index}_companion_${mateTitle.hashCode()}".hashCode().toLong()
                    } else {
                        plan.id
                    }

                    ScheduleDetailItem(
                        id = uniqueId,
                        title = "${plan.departureStation.name} → ${plan.arrivalStation.name}",
                        subtitle = mateTitle, // 동행자 제목을 subtitle에 표시
                        type = ScheduleItemType.TRAIN,
                        time = try {
                            plan.departureTime.toLocalTime().toString().substring(0, 5) // HH:mm 형식
                        } catch (e: Exception) {
                            ""
                        },
                        description = plan.trainType,
                        sequence = plan.index,
                        isCompleted = false,
                        trainInfo = TrainInfo(
                            trainType = plan.trainType,
                            departureTime = try {
                                plan.departureTime.toLocalTime().toString()
                            } catch (e: Exception) {
                                ""
                            },
                            arrivalTime = try {
                                plan.arrivalTime.toLocalTime().toString()
                            } catch (e: Exception) {
                                ""
                            },
                            duration = try {
                                "${java.time.Duration.between(plan.departureTime, plan.arrivalTime).toMinutes()}분"
                            } catch (e: Exception) {
                                ""
                            },
                            trainNumber = null, // TrainPlan에는 trainNumber가 없음
                            seatType = null
                        ),
                        dayIndex = 0 // 동행 플랜은 현재 선택된 날짜에 해당
                    )
                }
                is Plan.CustomPlan -> {
                    val uniqueId = if (plan.id == 0L) {
                        "${plan.title}_${plan.index}_companion_${mateTitle.hashCode()}".hashCode().toLong()
                    } else {
                        plan.id
                    }

                    ScheduleDetailItem(
                        id = uniqueId,
                        title = plan.title,
                        subtitle = mateTitle, // 동행자 제목을 subtitle에 표시
                        type = ScheduleItemType.CUSTOM,
                        time = plan.startTime?.toString()?.substring(0, 5), // HH:mm 형식
                        description = plan.content,
                        address = plan.address,
                        latitude = plan.latitude,
                        longitude = plan.longitude,
                        sequence = plan.index,
                        isCompleted = false,
                        dayIndex = 0 // 동행 플랜은 현재 선택된 날짜에 해당
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "convertPlanToScheduleDetailItem: Error converting plan", e)
            null
        }
    }
}