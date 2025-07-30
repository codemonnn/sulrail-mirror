package com.codemon.sulrail.data.remote.api

import com.codemon.sulrail.data.remote.dto.ApiResponse
import com.codemon.sulrail.data.remote.dto.BasicLoginRequest
import com.codemon.sulrail.data.remote.dto.BasicLoginResponse
import com.codemon.sulrail.data.remote.dto.OAuthLoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {

    @POST("/sign-in/basic")
    @FormUrlEncoded
    suspend fun basicLogin(
        @Field("username") username: String,
        @Field("password") password: String,
        @Header("Authorization") authorization: String
    ): Response<BasicLoginResponse>

    @POST("/auth/sign-in/oauth")
    suspend fun oauthLogin(
        @Body request: OAuthLoginRequest
    ): Response<ApiResponse>

    @POST("/auth/token/reissue")
    suspend fun reissueToken(): Response<ApiResponse>

    @POST("/auth/sign-out")
    suspend fun signOut(): Response<ApiResponse>
}