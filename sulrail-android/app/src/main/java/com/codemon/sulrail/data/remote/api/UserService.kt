package com.codemon.sulrail.data.remote.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.Query
import com.google.gson.annotations.SerializedName

interface UserService {
    @GET("/user/username/uniqueness")
    suspend fun checkUsernameUnique(
        @Query("username") username: String,
        @Query("key") key: String
    ): Response<UsernameCheckResponse>

    @GET("/user/nickname/uniqueness")
    suspend fun checkNicknameUnique(
        @Query("nickname") nickname: String
    ): Response<NicknameCheckResponse>

    @POST("/user/sign-up")
    suspend fun signUp(
        @Body request: SignUpRequest
    ): Response<Unit>

    @POST("/auth/issue-code")
    suspend fun sendAuthCode(
        @Body request: SendCodeRequest
    ): Response<SendCodeResponse>

    @POST("/auth/verify-code")
    suspend fun verifyAuthCode(
        @Body request: VerifyCodeRequest
    ): Response<VerifyCodeResponse>

}

data class UsernameCheckResponse(
    val success: Boolean,
    val isUnique: Boolean
)

data class NicknameCheckResponse(
    val success: Boolean,
    val isUnique: Boolean
)

data class SignUpRequest(
    val username: String,
    val password: String,
    val nickname: String,
    val phoneNumber: String
)

data class SendCodeRequest(
    val phone: String
)

data class SendCodeResponse(
    val success: Boolean,
    val isSent: Boolean
)

data class VerifyCodeRequest(
    val phone: String,
    val code: String,
    val username: String,
    val password: String
)

data class VerifyCodeResponse(
    val success: Boolean
)
