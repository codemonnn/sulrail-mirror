package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.mapper.MateMapper.toDTO
import com.codemon.sulrail.data.mapper.MateMapper.toDto
import com.codemon.sulrail.data.mapper.MateMapper.toEntity
import com.codemon.sulrail.data.mapper.MateMapper.toMateRecruitmentCreateDTO
import com.codemon.sulrail.data.mapper.MateMapper.toMateRecruitmentUpdateDTO
import com.codemon.sulrail.data.mapper.MateMapper.toQueryMap
import com.codemon.sulrail.data.mapper.MemberMapper.toEntity
import com.codemon.sulrail.data.mapper.ScheduleMapper.toEntity
import com.codemon.sulrail.data.remote.api.MateApi
import com.codemon.sulrail.data.remote.dto.mate.request.BookmarkCreateRequestDTO
import com.codemon.sulrail.domain.entity.mate.MateDashBoard
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentCreate
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitment
import com.codemon.sulrail.domain.entity.mate.MateReview
import com.codemon.sulrail.domain.entity.mate.MateReviewCreate
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.schedule.plan.Plan
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MateRepositoryImpl @Inject constructor(
    private val mateApi: MateApi
) : MateRepository {

    override suspend fun createMateRecruitment(entity: MateRecruitmentCreate): Result<Unit> {
        return try {
            val dto = entity.toMateRecruitmentCreateDTO()
            val response = mateApi.createMateRecruitment(dto)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to create mate recruitment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateMateRecruitment(entity: MateRecruitmentDetail): Result<Unit> {
        return try {
            val dto = entity.toMateRecruitmentUpdateDTO()
            val response = mateApi.patchMateRecruitment(entity.mateRecruitmentId, dto)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to update mate recruitment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteMateRecruitment(mateRecruitmentId: Long): Result<Unit> {
        return try {
            val response = mateApi.deleteMateRecruitment(mateRecruitmentId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete mate recruitment"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createBookmark(mateRecruitmentId: Long): Result<Unit> {
        return try {
            val dto = BookmarkCreateRequestDTO(mateRecruitmentId)
            val response = mateApi.createBookmark(dto)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to create bookmark"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteBookmark(mateRecruitmentId: Long): Result<Unit> {
        return try {
            val response = mateApi.deleteBookmark(mateRecruitmentId)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete bookmark"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMateRecruitmentList(filter: MateRecruitmentSearchFilter): Result<List<MateRecruitment>> {
        return try {
            val dto = filter.toDto()
            val queryMap = dto.toQueryMap()
            val response = mateApi.getMateRecruitmentList(queryMap)
            if (response.success) {
                val list = response.recruitments.map { it.toEntity() }
                Result.success(list)
            } else {
                Result.failure(Exception("Failed to fetch mate recruitment list"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMateRecruitmentDetail(mateRecruitmentId: Long): Result<MateRecruitmentDetail> {
        return try {
            val response = mateApi.getMateRecruitmentDetail(mateRecruitmentId)
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("Failed to fetch mate recruitment detail"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createMateReview(mateReviewCreate: MateReviewCreate): Result<Unit> {
        return try {
            val request = mateReviewCreate.toDTO()
            val response = mateApi.createMateReview(request)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to create mate review"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getMateDashBoard(): Result<MateDashBoard> {
        return try {
            val response = mateApi.getMateDashBoard()
            if (response.success) {
                Result.success(response.toEntity())
            } else {
                Result.failure(Exception("대시보드 데이터를 불러올 수 없습니다"))
            }
        } catch (e: retrofit2.HttpException) {
            when (e.code()) {
                404 -> Result.failure(Exception("대시보드 API를 찾을 수 없습니다"))
                500 -> Result.failure(Exception("서버 오류가 발생했습니다"))
                else -> Result.failure(Exception("네트워크 오류: ${e.message}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("대시보드를 불러오는 중 오류가 발생했습니다: ${e.message}"))
        }
    }

    override suspend fun getMateRecruitmentPlans(mateRecruitmentId: Long): Result<List<Plan>> {
        return try {
            val response = mateApi.getMateRecruitmentPlans(mateRecruitmentId)
            if (response.success) {
                Result.success(response.plans.map { it.toEntity() })
            } else {
                Result.failure(Exception("동행에 대한 플랜 목록을 불러올 수 없습니다."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("동행 플랜 목록을 불러오는 중 오류가 발생했습니다: ${e.message}"))
        }
    }

    override suspend fun getMateReviewee(mateRecruitmentId: Long): Result<List<BasicMember>> {
        return try {
            val response = mateApi.getMateReviewee(mateRecruitmentId)
            if (response.success) {
                Result.success(response.reviewees.map { it.toEntity() })
            } else {
                Result.failure(Exception("리뷰할 동행인 목록을 불러올 수 없습니다."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("리뷰할 동행인 목록을 불러오는 중 오류가 발생했습니다: ${e.message}"))
        }
    }
}