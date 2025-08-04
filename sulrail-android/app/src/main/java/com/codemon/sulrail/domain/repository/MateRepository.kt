package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary
import com.codemon.sulrail.domain.entity.mate.MateReview

interface MateRepository {
    suspend fun createMateRecruitment(entity: MateRecruitmentDetail): Result<Unit>
    suspend fun updateMateRecruitment(entity: MateRecruitmentDetail): Result<Unit>
    suspend fun deleteMateRecruitment(mateRecruitmentId: Long): Result<Unit>
    suspend fun createBookmark(entity: MateRecruitmentSummary): Result<Unit>
    suspend fun deleteBookmark(mateRecruitmentId: Long): Result<Unit>
    suspend fun getMateRecruitmentList(filter: MateRecruitmentFilter): Result<List<MateRecruitmentSummary>>
    suspend fun getMateRecruitmentDetail(mateRecruitmentId: Long): Result<MateRecruitmentDetail>
    suspend fun postMateReview(review: MateReview): Result<Unit>
}