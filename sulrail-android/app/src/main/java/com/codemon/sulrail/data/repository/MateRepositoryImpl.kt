package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.mapper.MateMapper.toCreateDto
import com.codemon.sulrail.data.mapper.MateMapper.toDto
import com.codemon.sulrail.data.mapper.MateMapper.toEntity
import com.codemon.sulrail.data.mapper.MateMapper.toQueryMap
import com.codemon.sulrail.data.mapper.MateMapper.toUpdateDto
import com.codemon.sulrail.data.remote.api.MateApi
import com.codemon.sulrail.domain.entity.mate.BookmarkEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetailEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentListFilterEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummaryEntity
import com.codemon.sulrail.domain.entity.mate.MateReviewEntity
import com.codemon.sulrail.domain.repository.MateRepository
import javax.inject.Inject

class MateRepositoryImpl @Inject constructor(
    private val mateApi: MateApi
) : MateRepository {

    override suspend fun createMateRecruitment(entity: MateRecruitmentEntity): Result<Unit> {
        return try {
            val dto = entity.toCreateDto()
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

    override suspend fun updateMateRecruitment(mateRecruitmentId: Long, entity: MateRecruitmentEntity): Result<Unit> {
        return try {
            val dto = entity.toUpdateDto()
            val response = mateApi.patchMateRecruitment(mateRecruitmentId, dto)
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

    override suspend fun createBookmark(bookmark: BookmarkEntity): Result<Unit> {
        return try {
            val dto = bookmark.toCreateDto()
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

    override suspend fun getMateRecruitmentList(filter: MateRecruitmentListFilterEntity): Result<List<MateRecruitmentSummaryEntity>> {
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

    override suspend fun getMateRecruitmentDetail(mateRecruitmentId: Long): Result<MateRecruitmentDetailEntity> {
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

    override suspend fun postMateReview(userId: Long, review: MateReviewEntity): Result<Unit> {
        return try {
            val dto = review.toDto()
            val response = mateApi.postMateReview(userId, dto)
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