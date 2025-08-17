package com.codemon.sulrail.domain.repository

import com.codemon.sulrail.domain.entity.mate.MateDashBoard
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentCreate
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentDetail
import com.codemon.sulrail.domain.entity.mate.MateRecruitmentSearchFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitment
import com.codemon.sulrail.domain.entity.mate.MateReview
import com.codemon.sulrail.domain.entity.mate.MateReviewCreate
import com.codemon.sulrail.domain.entity.member.BasicMember
import com.codemon.sulrail.domain.entity.schedule.plan.Plan

interface MateRepository {
    suspend fun createMateRecruitment(entity: MateRecruitmentCreate): Result<Unit>
    suspend fun updateMateRecruitment(entity: MateRecruitmentDetail): Result<Unit>
    suspend fun deleteMateRecruitment(mateRecruitmentId: Long): Result<Unit>
    suspend fun createBookmark(mateRecruitmentId: Long): Result<Unit>
    suspend fun deleteBookmark(mateRecruitmentId: Long): Result<Unit>
    suspend fun getMateRecruitmentList(filter: MateRecruitmentSearchFilter): Result<List<MateRecruitment>>
    suspend fun getMateRecruitmentDetail(mateRecruitmentId: Long): Result<MateRecruitmentDetail>
    suspend fun createMateReview(mateReviewCreate: MateReviewCreate): Result<Unit>
    suspend fun getMateDashBoard(): Result<MateDashBoard>
    suspend fun getMateRecruitmentPlans(mateRecruitmentId: Long): Result<List<Plan>>
    suspend fun getMateReviewee(mateRecruitmentId: Long): Result<List<BasicMember>>
}