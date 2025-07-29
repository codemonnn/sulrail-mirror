package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.ApiResponse
import com.codemon.sulrail.data.remote.dto.BasicLoginRequest
import com.codemon.sulrail.data.remote.dto.OAuthLoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("/auth/sign-in/basic")
    suspend fun basicLogin(
        @Body request: BasicLoginRequest
    ): Response<ApiResponse>

    @POST("/auth/sign-in/oauth")
    suspend fun oauthLogin(
        @Body request: OAuthLoginRequest
    ): Response<ApiResponse>

    @POST("/auth/token/reissue")
    suspend fun reissueToken(): Response<ApiResponse>

    @POST("/auth/sign-out")
    suspend fun signOut(): Response<ApiResponse>
}