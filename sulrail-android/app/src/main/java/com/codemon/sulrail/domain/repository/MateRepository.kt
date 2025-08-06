package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.mate.MateRecruitmentCreate
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummary
import com.codemon.sulrail.domain.entity.mate.MateReview

interface MateRepository {
    suspend fun createMateRecruitment(entity: MateRecruitmentCreate): Result<Unit>
    suspend fun updateMateRecruitment(entity: MateRecruitmentDetail): Result<Unit>
    suspend fun deleteMateRecruitment(mateRecruitmentId: Long): Result<Unit>
    suspend fun createBookmark(mateRecruitmentId: Long): Result<Unit>
    suspend fun deleteBookmark(mateRecruitmentId: Long): Result<Unit>
    suspend fun getMateRecruitmentList(filter: MateRecruitmentSearchFilter): Result<List<MateRecruitmentSummary>>
    suspend fun getMateRecruitmentDetail(mateRecruitmentId: Long): Result<MateRecruitmentDetail>
    suspend fun postMateReview(review: MateReview): Result<Unit>
}