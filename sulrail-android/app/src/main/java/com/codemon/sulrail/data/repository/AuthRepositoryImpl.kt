package com.codemon.sulrail.data.repository

import com.codemon.sulrail.data.local.TokenManager
import com.codemon.sulrail.data.remote.api.AuthApi
import android.util.Base64
import com.codemon.sulrail.data.remote.dto.BasicLoginRequest
import com.codemon.sulrail.data.remote.dto.BasicLoginResponse
import com.codemon.sulrail.domain.entity.TokenInfo
import com.codemon.sulrail.domain.repository.AuthRepository
import okhttp3.CookieJar
import okhttp3.HttpUrl.Companion.toHttpUrl
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager,
    private val cookieJar: CookieJar
) : AuthRepository {
    
    private val baseUrl = "https://i13d105.p.ssafy.io/"

    override suspend fun basicLogin(username: String, password: String): Result<TokenInfo> {
        return try {
            // HTTP Basic Authentication 헤더 생성
            val credentials = "$username:$password"
            val encodedCredentials = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)
            val authHeader = "Basic $encodedCredentials"
            
            val response = authApi.basicLogin(username, password, authHeader)

            if (response.isSuccessful && response.body()?.success == true) {
                val loginResponse = response.body()!!
                
                // 쿠키에서 토큰 추출
                val tokens = extractTokensFromCookies()
                val tokenInfo = TokenInfo(
                    accessToken = tokens.first ?: "temp_access_token_${loginResponse.userId}",
                    refreshToken = tokens.second ?: "temp_refresh_token_${loginResponse.userId}"
                )
                
                // 토큰 저장 (백업용)
                tokenManager.saveTokens(tokenInfo.accessToken, tokenInfo.refreshToken)

                Result.success(tokenInfo)
            } else {
                val errorMsg = "Login failed - success: ${response.body()?.success}, code: ${response.code()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun reissueToken(): Result<TokenInfo> {
        return try {
            val response = authApi.reissueToken()

            if (response.isSuccessful && response.body()?.success == true) {
                // 쿠키에서 토큰 추출
                val tokens = extractTokensFromCookies()
                val tokenInfo = TokenInfo(
                    accessToken = tokens.first ?: "temp_new_access_token",
                    refreshToken = tokens.second ?: "temp_new_refresh_token"
                )
                
                // 토큰 저장 (백업용)
                tokenManager.saveTokens(tokenInfo.accessToken, tokenInfo.refreshToken)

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
                // 쿠키와 토큰 모두 정리
                clearAllTokens()
                Result.success(true)
            } else {
                Result.failure(Exception("Sign out failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun validateToken(): Result<Boolean> {
        return try {
            val response = authApi.validateToken()
            
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(true)
            } else {
                Result.failure(Exception("Token validation failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun hasStoredTokens(): Boolean {
        // 쿠키와 로컬 저장소 둘 다 확인
        val httpUrl = baseUrl.toHttpUrl()
        val cookies = cookieJar.loadForRequest(httpUrl)
        val hasCookieTokens = cookies.any { it.name == "access_token" || it.name == "refresh_token" }
        val hasLocalTokens = tokenManager.hasTokens()
        
        return hasCookieTokens || hasLocalTokens
    }

    private fun extractTokensFromCookies(): Pair<String?, String?> {
        val httpUrl = baseUrl.toHttpUrl()
        val cookies = cookieJar.loadForRequest(httpUrl)
        
        var accessToken: String? = null
        var refreshToken: String? = null
        
        cookies.forEach { cookie ->
            when (cookie.name) {
                "access_token" -> accessToken = cookie.value
                "refresh_token" -> refreshToken = cookie.value
            }
        }
        
        return Pair(accessToken, refreshToken)
    }
    
    private fun clearAllTokens() {
        // 쿠키 정리
        try {
            val httpUrl = baseUrl.toHttpUrl()
            val cookies = cookieJar.loadForRequest(httpUrl)
            // PersistentCookieJar는 clear 메서드가 있지만 CookieJar 인터페이스에는 없음
            // 실제로는 로그아웃 API가 서버에서 쿠키를 삭제해야 함
        } catch (e: Exception) {
            // 쿠키 정리 실패는 무시
        }
        
        // 로컬 토큰 정리
        kotlinx.coroutines.runBlocking {
            tokenManager.clearTokens()
        }
    }
}