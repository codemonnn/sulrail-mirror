package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.*
import com.codemon.sulrail.data.remote.dto.member.request.FcmTokenRequestDTO
import com.codemon.sulrail.data.remote.dto.member.MemberInfoResponseDTO
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface UserApi {
    @GET("/user/username/uniqueness")
    suspend fun checkUsernameUnique(
        @Query("username") username: String,
        @Query("key") key: String
    ): Response<UsernameCheckResponse>

    @GET("/user/nickname/uniqueness")
    suspend fun checkNicknameUnique(
        @Query("nickname") nickname: String
    ): Response<NicknameCheckResponse>

    @Multipart
    @POST("/user/sign-up")
    suspend fun signUp(
        @Part("username") username: RequestBody,
        @Part("password") password: RequestBody,
        @Part("nickname") nickname: RequestBody,
        @Part("name") name: RequestBody,
        @Part("phone") phone: RequestBody,
        @Part("gender") gender: RequestBody,
        @Part("birthDate") birthDate: RequestBody,
        @Part("introduction") introduction: RequestBody?,
        @Part("mbti") mbti: RequestBody?,
        @Part profile: MultipartBody.Part?,
        @Part("key") key: RequestBody,
    ): Response<Unit>

    @POST("/auth/issue-code")
    suspend fun sendAuthCode(
        @Body request: SendCodeRequest
    ): Response<SendCodeResponse>

//    test url
//    @POST("/private/auth/verify-code")
    @POST("/auth/verify-code")
    suspend fun verifyAuthCode(
        @Body request: VerifyCodeRequest,
    ): Response<VerifyCodeResponse>

    @POST("/user/fcm-token")
    suspend fun registerFcmToken(
        @Body request: FcmTokenRequestDTO
    ): CommonResponse
    
    @GET("/user/{user-id}/info")
    suspend fun getUserInfo(
        @Path("user-id") userId: Long
    ): Response<MemberInfoResponseDTO>
}
