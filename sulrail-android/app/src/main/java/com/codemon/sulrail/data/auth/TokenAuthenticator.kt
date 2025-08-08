package com.codemon.sulrail.data.auth

import android.util.Log
import com.codemon.sulrail.data.remote.api.AuthApi
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenAuthenticator @Inject constructor(
    private val authApi: AuthApi,
    private val authTokenManager: AuthTokenManager,
    private val authEventManager: AuthEventManager
) : Authenticator {
    
    companion object {
        private const val TAG = "TokenAuthenticator"
        private const val MAX_RETRY_COUNT = 3
    }
    
    override fun authenticate(route: Route?, response: Response): Request? {
        Log.d(TAG, "토큰 인증 실패 감지: ${response.code}")
        
        // 401 Unauthorized가 아니면 재시도하지 않음
        if (response.code != 401) {
            Log.d(TAG, "401이 아닌 응답: ${response.code}")
            return null
        }
        
        // 이미 재시도한 요청인지 확인 (무한 재시도 방지 위해 최대 3회)
        val retryCount = response.request.header("Retry-Count")?.toIntOrNull() ?: 0
        if (retryCount >= MAX_RETRY_COUNT) {
            Log.e(TAG, "최대 재시도 횟수 초과: $retryCount")
            return null
        }
        
        return runBlocking {
            try {
                // 이미 다른 요청에서 토큰 갱신 중인지 확인
                if (authTokenManager.isTokenRefreshing()) {
                    Log.d(TAG, "다른 요청에서 토큰 갱신 중, 대기...")
                    authTokenManager.waitForTokenRefresh()
                    // 갱신 완료 후 원래 요청 재시도
                    return@runBlocking buildRetryRequest(response.request, retryCount + 1)
                }
                
                // 토큰 갱신 실행
                authTokenManager.executeTokenRefresh {
                    refreshToken()
                }
                
                // 갱신 성공 시 원래 요청 재시도
                buildRetryRequest(response.request, retryCount + 1)
                
            } catch (e: Exception) {
                Log.e(TAG, "토큰 갱신 실패", e)
                
                // 토큰 갱신 실패 시 로그아웃 처리 (필요시)
                handleTokenRefreshFailure(e)
                
                null // 재시도하지 않음
            }
        }
    }
    
    private suspend fun refreshToken() {
        Log.d(TAG, "토큰 갱신 API 호출")
        
        val response = authApi.reissueToken()
        
        if (response.isSuccessful) {
            Log.d(TAG, "토큰 갱신 성공")
            // 새로운 토큰은 서버에서 Set-Cookie로 자동 설정
        } else {
            Log.e(TAG, "토큰 갱신 실패: ${response.code()} - ${response.message()}")
            throw TokenRefreshException("토큰 갱신 API 실패: ${response.code()}")
        }
    }
    
    private fun buildRetryRequest(originalRequest: Request, retryCount: Int): Request {
        return originalRequest.newBuilder()
            .header("Retry-Count", retryCount.toString())
            .build()
    }
    
    private fun handleTokenRefreshFailure(exception: Exception) {
        Log.e(TAG, "토큰 갱신 최종 실패, 로그아웃 처리 필요", exception)
        
        // 인증 실패 이벤트 발생
        when {
            exception is TokenRefreshException && exception.message?.contains("401") == true -> {
                Log.w(TAG, "Refresh token도 만료됨, 재로그인 필요")
                authEventManager.emitAuthEvent(AuthEvent.TokenExpired)
            }
            else -> {
                Log.w(TAG, "토큰 갱신 중 오류 발생, 인증 재시도 필요")
                authEventManager.emitAuthEvent(AuthEvent.UnauthorizedAccess)
            }
        }
    }
}

class TokenRefreshException(message: String) : Exception(message)