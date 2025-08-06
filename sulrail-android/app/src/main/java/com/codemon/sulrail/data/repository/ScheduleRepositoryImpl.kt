package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.mapper.ScheduleMapper.toDTO
import com.codemon.sulrail.data.mapper.ScheduleMapper.toEntity
import com.codemon.sulrail.data.mapper.ScheduleMapper.toQueryMap
import com.codemon.sulrail.data.remote.api.ScheduleApi
import com.codemon.sulrail.data.remote.dto.schedule.request.ScheduleCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlacePlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.CustomPlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.TrainPlanCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.schedule.request.PlanSequenceUpdateRequestDTO
import com.codemon.sulrail.domain.entity.schedule.Schedule
import com.codemon.sulrail.domain.entity.composite.AiRecommendedCourse
import com.codemon.sulrail.domain.entity.composite.ScheduleWithDetails
import com.codemon.sulrail.domain.entity.schedule.ScheduleSearchFilter
import com.codemon.sulrail.domain.repository.ScheduleRepository
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleRepositoryImpl @Inject constructor(
     private val scheduleApi: ScheduleApi
) : ScheduleRepository {

    override suspend fun getCurrentSchedules(memberId: Long): List<ScheduleWithDetails> {
        // 더미 데이터로 대체
        delay(500) // 네트워크 지연 시뮬레이션
        return getMockSchedules(memberId)
    }

    override suspend fun getAiRecommendedCourses(): List<AiRecommendedCourse> {
        delay(300)
        return getMockAiCourses()
    }

    override suspend fun getScheduleById(scheduleId: Long): Schedule? {
        delay(200)
        return getMockSchedules(1L).find {
            it.schedule.scheduleId == scheduleId
        }?.schedule
    }

    // 새로운 API 연동 메서드들
    override suspend fun createSchedule(title: String, startDate: String, endDate: String): Result<Long> {
        return try {
            val request = ScheduleCreateRequestDTO(
                title = title,
                startDate = startDate,
                endDate = endDate
            )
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

    override suspend fun createPlacePlan(scheduleId: Long, placeId: Long, date: String, startTime: String?): Result<Long> {
        return try {
            val localDate = LocalDate.parse(date)
            val dateTime = startTime?.let { LocalDateTime.parse("${date}T${it}:00") }
            
            val request = PlacePlanCreateRequestDTO(
                scheduleId = scheduleId,
                placeId = placeId,
                date = localDate,
                time = dateTime
            )
            val response = scheduleApi.createPlacePlan(request)
            Result.success(response.planId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createTrainPlan(scheduleId: Long, trainType: String, departureStationId: Long, arrivalStationId: Long, departureTime: String, arrivalTime: String): Result<Long> {
        return try {
            val request = TrainPlanCreateRequestDTO(
                scheduleId = scheduleId,
                trainType = trainType,
                startStationId = departureStationId,
                endStationId = arrivalStationId,
                departTime = LocalDateTime.parse(departureTime),
                arriveTime = LocalDateTime.parse(arrivalTime)
            )
            val response = scheduleApi.createTrainPlan(request)
            Result.success(response.planId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createCustomPlan(scheduleId: Long, date: String, startTime: String?, title: String, content: String?, address: String, latitude: Double?, longitude: Double?): Result<Long> {
        return try {
            val localDate = LocalDate.parse(date)
            val dateTime = startTime?.let { LocalDateTime.parse("${date}T${it}:00") }
            
            val request = CustomPlanCreateRequestDTO(
                scheduleId = scheduleId,
                date = localDate,
                startTime = dateTime,
                title = title,
                content = content,
                address = address
            )
            val response = scheduleApi.createCustomPlan(request)
            Result.success(response.planId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlanSequence(planSequences: List<Pair<Long, Int>>): Result<Unit> {
        return try {
            // PlanSequenceUpdateRequestDTO의 실제 구조에 맞게 수정 필요
            // 현재 구조로는 단일 플랜의 위치 변경만 가능해 보임
            // 실제 API 스펙에 맞게 구현해야 함
            Result.failure(Exception("updatePlanSequence needs proper implementation based on actual API spec"))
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
                Result.failure(Exception("Failed to delete plan"))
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
            if (response.success) {
                Result.success(response.schedule.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch schedule detail"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getMockSchedules(memberId: Long): List<ScheduleWithDetails> {
        // 빈 일정 상태를 보기 위해 임시로 빈 리스트 반환
        return emptyList()

        // 원래 더미 데이터 (필요시 위의 return emptyList() 주석처리하고 사용)
        /*
        return listOf(
            ScheduleWithDetails(
                schedule = Schedule(
                    scheduleId = 1L,
                    ownerId = memberId,
                    title = "부산여행",
                    startDate = "2025-08-11",
                    endDate = "2025-08-13",
                    createdAt = "2025-08-01T10:00:00",
                    updatedAt = "2025-08-01T10:00:00",
                    aiCreated = false
                ),
                owner = Member(
                    memberId = memberId,
                    username = "user123",
                    password = "",
                    googleEmail = null,
                    kakaoEmail = null,
                    name = "서현호",
                    phone = "010-1234-5678",
                    birthDate = "1999-07-05",
                    gender = Gender.MALE,
                    nickname = "서현호",
                    profile = null,
                    introduction = "안녕하세요 서현호입니다.\n99년생이고 자유로운 여행을 좋아합니다.\n성별무관 연령무관 같이 즐겁게 여행해요~!",
                    mbti = MBTI.ENFP,
                    createdAt = "2025-07-01T09:00:00",
                    updatedAt = "2025-08-01T09:00:00"
                ),
                planCount = 5,
                trainCount = 2,
                route = "서울 → 부산"
            ),
            ScheduleWithDetails(
                schedule = Schedule(
                    scheduleId = 2L,
                    ownerId = memberId,
                    title = "서울 - 구미 - 대구 - 부산 45박 46일",
                    startDate = "2032-12-32",
                    endDate = "2033-01-35",
                    createdAt = "2025-07-25T14:00:00",
                    updatedAt = "2025-07-25T14:00:00",
                    aiCreated = true
                ),
                owner = Member(
                    memberId = memberId,
                    username = "user123",
                    password = "",
                    googleEmail = null,
                    kakaoEmail = null,
                    name = "서현호",
                    phone = "010-1234-5678",
                    birthDate = "1999-07-05",
                    gender = Gender.MALE,
                    nickname = "서현호",
                    profile = null,
                    introduction = "안녕하세요 서현호입니다.",
                    mbti = MBTI.ENFP,
                    createdAt = "2025-07-01T09:00:00",
                    updatedAt = "2025-08-01T09:00:00"
                ),
                planCount = 4,
                trainCount = 2,
                route = "서울 → 부산"
            )
        ) */

    }

    private fun getMockAiCourses(): List<AiRecommendedCourse> {
        return listOf(
            AiRecommendedCourse(
                id = "ai_course_1",
                title = "서울 - 대전 - 부산 핫플레이스",
                route = "서울 → 부산",
                duration = "3박 4일",
                description = "KTX를 타고 떠나는 부산 여행, 해운대와 감천문화마을을 둘러보세요",
                isHot = true,
                isNew = false,
                imageUrl = "https://drive.google.com/uc?export=view&id=13kTQbYybAQuFPprX06-suNiZUAllVJBZ"
            ),
            AiRecommendedCourse(
                id = "ai_course_2",
                title = "안동 - 영주 - 서비 제천",
                route = "안동 → 영주",
                duration = "1박 2일",
                description = "전통과 자연이 만나는 곳, 한국의 아름다운 전통문화를 체험하세요",
                isHot = false,
                isNew = true,
                imageUrl = "https://drive.google.com/uc?export=view&id=1xkzMM8OlKttXEqutd8invLaYvnfOsU3I"
            ),
            AiRecommendedCourse(
                id = "ai_course_3",
                title = "여수 밤바다 낭만 여행",
                route = "서울 → 여수",
                duration = "2박 3일",
                description = "아름다운 여수 밤바다와 맛있는 남도 음식을 즐기는 여행",
                isHot = false,
                isNew = false,
                imageUrl = "https://drive.google.com/uc?export=view&id=1VtCa86LyCp50aoa_ZgZbjQSVbHkwm-lv"
            )
        )
    }
}