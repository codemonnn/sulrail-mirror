package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.CommonResponse
import com.codemon.sulrail.data.remote.dto.mate.BookmarkCreateRequest
import com.codemon.sulrail.data.remote.dto.mate.MateCreateRequest
import com.codemon.sulrail.data.remote.dto.mate.MateRecruitmentDetailResponse
import com.codemon.sulrail.data.remote.dto.mate.MateRecruitmentListResponse
import com.codemon.sulrail.data.remote.dto.mate.MateReviewCreateRequest
import com.codemon.sulrail.data.remote.dto.mate.MateUpdateRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.QueryMap

interface MateApi {

    // 동행 구인 글 생성
    @POST("/mate")
    suspend fun createMateRecruitment(
        @Body request: MateCreateRequest
    ): CommonResponse

    // 동행 구인 글 수정
    @PATCH("/mate/{mateRecruitmentId}")
    suspend fun patchMateRecruitment(
        @Path("mateRecruitmentId") mateRecruitmentId: Long,
        @Body request: MateUpdateRequest
    ): CommonResponse

    // 동행 구인 글 삭제
    @DELETE("/mate/{mateRecruitmentId}")
    suspend fun deleteMateRecruitment(
        @Path("mateRecruitmentId") mateRecruitmentId: Long
    ): CommonResponse

    // 동행 구인 글 북마크 등록
    @POST("/mate/bookmark")
    suspend fun createBookmark(
        @Body request: BookmarkCreateRequest
    ): CommonResponse
    
    // 동행 구인 글 북마크 삭제
    @DELETE("/mate/bookmark/{mateRecruitmentId}")
    suspend fun deleteBookmark(
        @Path("mateRecruitmentId") mateRecruitmentId: Long
    ): CommonResponse

    // 동행 구인 글 목록 조회
    @GET("/mate")
    suspend fun getMateRecruitmentList(
        @QueryMap params: Map<String, @JvmSuppressWildcards Any?>
    ): MateRecruitmentListResponse

    // 동행 구인 글 상세 조회
    @GET("/mate/recruitment/{mateRecruitmentId}")
    suspend fun getMateRecruitmentDetail(
        @Path("mateRecruitmentId") mateRecruitmentId: Long
    ): MateRecruitmentDetailResponse

    // 동행 메이트 평가
    @POST("/user/{userId}/mate-review")
    suspend fun postMateReview(
        @Path("userId") userId: Long,
        @Body request: MateReviewCreateRequest
    ): CommonResponse
}