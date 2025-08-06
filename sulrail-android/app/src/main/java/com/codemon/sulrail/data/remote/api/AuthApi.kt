package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.ApiResponse
import com.codemon.sulrail.data.remote.dto.BasicLoginRequest
import com.codemon.sulrail.data.remote.dto.BasicLoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/sign-in/basic")
    @FormUrlEncoded
    suspend fun basicLogin(
        @Field("username") username: String,
        @Field("password") password: String,
        @Header("Authorization") authorization: String
    ): Response<BasicLoginResponse>

    @POST("/auth/token/reissue")
    suspend fun reissueToken(): Response<ApiResponse>

    @POST("/auth/sign-out")
    suspend fun signOut(): Response<ApiResponse>

    @POST("/auth/token/validate")
    suspend fun validateToken(): Response<ApiResponse>
}