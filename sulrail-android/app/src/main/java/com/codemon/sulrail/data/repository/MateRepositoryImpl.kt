package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.mapper.MateMapper.toDto
import com.codemon.sulrail.data.mapper.MateMapper.toEntity
import com.codemon.sulrail.data.mapper.MateMapper.toMateRecruitmentCreateDTO
import com.codemon.sulrail.data.mapper.MateMapper.toMateRecruitmentUpdateDTO
import com.codemon.sulrail.data.mapper.MateMapper.toQueryMap
import com.codemon.sulrail.data.remote.api.MateApi
import com.codemon.sulrail.data.remote.dto.mate.request.BookmarkCreateRequestDTO
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentCreate
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary
import com.codemon.sulrail.domain.entity.mate.MateReview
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

    override suspend fun getMateRecruitmentList(filter: MateRecruitmentSearchFilter): Result<List<MateRecruitmentSummary>> {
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

    override suspend fun postMateReview(review: MateReview): Result<Unit> {
        return try {
            val dto = review.toDto()
            val response = mateApi.createMateReview(review.userId, dto)
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to create mate review"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}