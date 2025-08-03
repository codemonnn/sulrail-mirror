package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.mate.BookmarkEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetailEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentListFilterEntity
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSummaryEntity
import com.codemon.sulrail.domain.entity.mate.MateReviewEntity

interface MateRepository {
    suspend fun createMateRecruitment(entity: MateRecruitmentEntity): Result<Unit>
    suspend fun updateMateRecruitment(mateRecruitmentId: Long, entity: MateRecruitmentEntity): Result<Unit>
    suspend fun deleteMateRecruitment(mateRecruitmentId: Long): Result<Unit>
    suspend fun createBookmark(bookmark: BookmarkEntity): Result<Unit>
    suspend fun deleteBookmark(mateRecruitmentId: Long): Result<Unit>
    suspend fun getMateRecruitmentList(filter: MateRecruitmentListFilterEntity): Result<List<MateRecruitmentSummaryEntity>>
    suspend fun getMateRecruitmentDetail(mateRecruitmentId: Long): Result<MateRecruitmentDetailEntity>
    suspend fun postMateReview(userId: Long, review: MateReviewEntity): Result<Unit>
}