package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.member.BasicLoginResponseDTO
import com.codemon.sulrail.data.remote.dto.CommonResponse
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface AuthApi {

//    @POST("auth/sign-in/basic")
//    suspend fun basicLogin(
//        @Body request: BasicLoginRequestDTO
//    ): Response<BasicLoginResponseDTO>

    @POST("auth/sign-in/basic")
    @FormUrlEncoded
    suspend fun basicLogin(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<BasicLoginResponseDTO>

    @POST("/auth/token/reissue")
    suspend fun reissueToken(): Response<CommonResponse>

    @POST("/auth/sign-out")
    suspend fun signOut(): Response<CommonResponse>
}