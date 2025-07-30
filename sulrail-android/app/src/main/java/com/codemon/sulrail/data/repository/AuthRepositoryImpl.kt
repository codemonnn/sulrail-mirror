package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.local.TokenManager
import com.codemon.sulrail.data.remote.api.AuthApi
import android.util.Base64
import com.codemon.sulrail.data.remote.dto.BasicLoginRequest
import com.codemon.sulrail.data.remote.dto.BasicLoginResponse
import com.codemon.sulrail.data.remote.dto.OAuthLoginRequest
import com.codemon.sulrail.data.remote.dto.TokenInfo
import com.codemon.sulrail.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun basicLogin(username: String, password: String): Result<TokenInfo> {
        return try {
            // HTTP Basic Authentication 헤더 생성
            val credentials = "$username:$password"
            val encodedCredentials = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
            val authHeader = "Basic $encodedCredentials"
            
            val response = authApi.basicLogin(username, password, authHeader)

            if (response.isSuccessful && response.body()?.success == true) {
                val loginResponse = response.body()!!
                
                // 서버에서 토큰을 주지 않으므로 userId를 기반으로 임시 토큰 생성
                val accessToken = "user_${loginResponse.userId}_access_token"
                val refreshToken = "user_${loginResponse.userId}_refresh_token"

                val tokenInfo = TokenInfo(accessToken, refreshToken)
                tokenManager.saveTokens(accessToken, refreshToken)

                Result.success(tokenInfo)
            } else {
                val errorMsg = "Login failed - success: ${response.body()?.success}, code: ${response.code()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun oauthLogin(type: String): Result<TokenInfo> {
        return try {
            val request = OAuthLoginRequest(type)
            val response = authApi.oauthLogin(request)

            if (response.isSuccessful && response.body()?.success == true) {
                // 임시로 가정: 헤더에서 토큰을 추출
                val accessToken = response.headers()["Authorization"] ?: "temp_access_token"
                val refreshToken = response.headers()["Refresh-Token"] ?: "temp_refresh_token"

                val tokenInfo = TokenInfo(accessToken, refreshToken)
                tokenManager.saveTokens(accessToken, refreshToken)

                Result.success(tokenInfo)
            } else {
                Result.failure(Exception("OAuth login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun reissueToken(): Result<TokenInfo> {
        return try {
            val response = authApi.reissueToken()

            if (response.isSuccessful && response.body()?.success == true) {
                val accessToken = response.headers()["Authorization"] ?: "temp_new_access_token"
                val refreshToken = response.headers()["Refresh-Token"] ?: "temp_new_refresh_token"

                val tokenInfo = TokenInfo(accessToken, refreshToken)
                tokenManager.saveTokens(accessToken, refreshToken)

                Result.success(tokenInfo)
            } else {
                Result.failure(Exception("Token reissue failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut(): Result<Boolean> {
        return try {
            val response = authApi.signOut()

            if (response.isSuccessful && response.body()?.success == true) {
                tokenManager.clearTokens()
                Result.success(true)
            } else {
                Result.failure(Exception("Sign out failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}