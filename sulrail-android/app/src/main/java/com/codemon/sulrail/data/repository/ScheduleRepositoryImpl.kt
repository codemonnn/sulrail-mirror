package com.codemon.sulrail.data.repository

import android.util.Log
import com.codemon.sulrail.data.mapper.ScheduleMapper.toDTO
import com.codemon.sulrail.data.mapper.ScheduleMapper.toEntity
import com.codemon.sulrail.data.mapper.ScheduleMapper.toQueryMap
import com.codemon.sulrail.data.remote.api.ScheduleApi
import com.codemon.sulrail.data.remote.dto.schedule.request.MateScheduleCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleAiRecreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleAiConfirmedRequestDTO
import com.codemon.sulrail.domain.entity.schedule.ClosestSchedule
import com.codemon.sulrail.domain.entity.schedule.MateScheduleCreate
import com.codemon.sulrail.domain.entity.mate.MateGuest
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlacePlanUpdate
import com.codemon.sulrail.domain.entity.schedule.plan.TrainPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.CustomPlanCreate
import com.codemon.sulrail.domain.entity.schedule.plan.PlanSequenceUpdate
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.schedule.ScheduleCreate
import com.codemon.sulrail.domain.entity.schedule.ScheduleAiCreate
import com.codemon.sulrail.domain.entity.schedule.ScheduleGuest
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.repository.ScheduleRepository
import com.codemon.sulrail.presentation.navigation.Screen
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepositoryImpl @Inject constructor(
     private val scheduleApi: ScheduleApi
) : ScheduleRepository {

    // API 연동 메서드들
    override suspend fun createSchedule(scheduleCreate: ScheduleCreate): Result<Long> {
        return try {
            val request = scheduleCreate.toDTO()
            val response = scheduleApi.createSchedule(request)
            Result.success(response.scheduleId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSchedule(scheduleId: Long): Result<Unit> {
        return try {
            val response = scheduleApi.deleteSchedule(scheduleId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete schedule"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createPlacePlan(placePlanCreate: PlacePlanCreate): Result<Long> {
        return try {
            val request = placePlanCreate.toDTO()
            val response = scheduleApi.createPlacePlan(request)
            Result.success(response.planId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlacePlan(placePlanUpdate: PlacePlanUpdate): Result<Unit> {
        return try {
            val request = placePlanUpdate.toDTO()
            scheduleApi.updatePlacePlan(request)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createTrainPlan(trainPlanCreate: TrainPlanCreate): Result<Long> {
        return try {
            val request = trainPlanCreate.toDTO()
            val response = scheduleApi.createTrainPlan(request)
            Result.success(response.planId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createCustomPlan(customPlanCreate: CustomPlanCreate): Result<Long> {
        return try {
            val request = customPlanCreate.toDTO()
            val response = scheduleApi.createCustomPlan(request)
            Result.success(response.planId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlanSequence(planSequenceUpdate: PlanSequenceUpdate): Result<Unit> {
        return try {
            val request = planSequenceUpdate.toDTO()
            val response = scheduleApi.updatePlanSequence(request)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("플랜 순서 변경 실패"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deletePlan(planId: Long): Result<Unit> {
        return try {
            val response = scheduleApi.deletePlan(planId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("플랜 삭제 실패"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSchedules(filter: ScheduleSearchFilter): Result<List<Schedule>> {
        return try {
            val dto = filter.toDTO()
            val queryMap = dto.toQueryMap()
            val response = scheduleApi.getSchedule(queryMap)
            if (response.success) {
                val list = response.schedules.map { it.toEntity() }
                Result.success(list)
            } else {
                Result.failure(Exception("Failed to fetch schedule list"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getScheduleDetail(scheduleId: Long): Result<Schedule> {
        return try {
            val response = scheduleApi.getScheduleDetail(scheduleId)
            Result.success(response.toEntity())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createAiSchedule(scheduleAiCreate: ScheduleAiCreate): Result<String> {
        return try {
            val request = scheduleAiCreate.toDTO()
            val response = scheduleApi.createAiSchedule(request)
            Result.success(response.aiCreationId) // aiCreationId 문자열 반환
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAiScheduleDetail(aiCreatedId: String): Result<Schedule> {
        return try {
            val response = scheduleApi.getAiScheduleDetail(aiCreatedId)
            Result.success(response.toEntity()) // 전체 Schedule 객체 반환
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun recreateAiSchedule(aiCreatedId: String): Result<String> {
        return try {
            val request = ScheduleAiRecreateRequestDTO(aiCreationId = aiCreatedId)
            val response = scheduleApi.recreateAiSchedule(request)
            Result.success(response.aiCreationId) // aiCreationId 문자열 반환
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun confirmAiSchedule(aiCreatedId: String): Result<Long> {
        return try {
            val request = ScheduleAiConfirmedRequestDTO(aiCreationId = aiCreatedId)
            val response = scheduleApi.confirmAiSchedule(request)
            if (response.success) {
                Result.success(response.scheduleId)
            } else {
                Result.failure(Exception("AI 스케줄 확정에 실패했습니다"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createMateSchedule(mateScheduleCreate: MateScheduleCreate): Result<Unit> {
        return try {
            val request = MateScheduleCreateRequestDTO(mateScheduleCreate.mateRecruitmentId)
            val response = scheduleApi.createMateSchedule(mateScheduleCreate.scheduleId, request)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("동행 스케줄을 내 계획에 추가하는데 실패했습니다."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getScheduleGuest(scheduleGuest: ScheduleGuest) : Result<List<MateGuest>> {
        return try {
            val dateString = scheduleGuest.date.toString() // LocalDate를 String으로 변환
            val response = scheduleApi.getScheduleGuest(scheduleGuest.scheduleId, dateString)
            Result.success(response.mates.map { it.toEntity() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getClosestSchedule(): Result<ClosestSchedule?> {
        return try {
            val response = scheduleApi.getClosestSchedule()
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Log.e("ScheduleRepositoryImpl", "getClosestSchedule error", e)
            Result.failure(e)
        }
    }

}