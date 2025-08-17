package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.CommonResponse
import com.codemon.sulrail.data.remote.dto.mate.request.BookmarkCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.request.MateCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.response.MateRecruitmentDetailResponse
import com.codemon.sulrail.data.remote.dto.mate.response.MateRecruitmentListResponseDTO
import com.codemon.sulrail.data.remote.dto.mate.request.MateReviewCreateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.request.MateUpdateRequestDTO
import com.codemon.sulrail.data.remote.dto.mate.response.MateDashBoardResponseDTO
import com.codemon.sulrail.data.remote.dto.mate.response.MateRecruitmentPlansResponseDTO
import com.codemon.sulrail.data.remote.dto.mate.response.MateRevieweeResponseDTO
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
        @Body request: MateCreateRequestDTO
    ): CommonResponse

    // 동행 구인 글 수정
    @PATCH("/mate/{mateRecruitmentId}")
    suspend fun patchMateRecruitment(
        @Path("mateRecruitmentId") mateRecruitmentId: Long,
        @Body request: MateUpdateRequestDTO
    ): CommonResponse

    // 동행 구인 글 삭제
    @DELETE("/mate/{mateRecruitmentId}")
    suspend fun deleteMateRecruitment(
        @Path("mateRecruitmentId") mateRecruitmentId: Long
    ): CommonResponse

    // 동행 구인 글 북마크 등록
    @POST("/mate/bookmark")
    suspend fun createBookmark(
        @Body request: BookmarkCreateRequestDTO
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
    ): MateRecruitmentListResponseDTO

    // 동행 구인 글 상세 조회
    @GET("/mate/{mateRecruitmentId}")
    suspend fun getMateRecruitmentDetail(
        @Path("mateRecruitmentId") mateRecruitmentId: Long
    ): MateRecruitmentDetailResponse

    @GET("/mate/{mateRecruitmentId}/plan")
    suspend fun getMateRecruitmentPlans(
        @Path("mateRecruitmentId") mateRecruitmentId: Long
    ): MateRecruitmentPlansResponseDTO

    // 동행 메이트 평가
    @POST("/user/{userId}/mate-review")
    suspend fun createMateReview(
        @Path("userId") userId: Long,
        @Body request: MateReviewCreateRequestDTO
    ): CommonResponse

    // 동행 메인 페이지 대시보드
    @GET("/mate/dashboard")
    suspend fun getMateDashBoard(): MateDashBoardResponseDTO

    // 리뷰할 동행인 조회
    @GET("/mate/{mate-recruitment-id}/reviewee")
    suspend fun getMateReviewee(
        @Path("mate-recruitment-id") mateRecruitmentId: Long
    ): MateRevieweeResponseDTO
}