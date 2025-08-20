package com.codemon.sulrail.data.repository

import android.util.Log
import com.codemon.sulrail.data.local.UserDataManager
import com.codemon.sulrail.data.remote.api.AuthApi
import com.codemon.sulrail.domain.repository.AuthRepository
import com.franmontiel.persistentcookiejar.PersistentCookieJar
import okhttp3.CookieJar
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val userDataManager: UserDataManager,
    private val cookieJar: CookieJar,
) : AuthRepository {

    override suspend fun basicLogin(username: String, password: String): Result<Long> {
        return try {
            val response = authApi.basicLogin(username, password)

            val loginResponse = response.body()
            val setCookieHeaders = response.headers().values("Set-Cookie")

            if (response.isSuccessful && loginResponse?.userId != null) {
                userDataManager.saveMemberId(loginResponse.userId)

                val accessToken = extractAccessToken(setCookieHeaders)
                if (accessToken != null) {
                    userDataManager.saveKey(accessToken)
                    Log.d(TAG, "AccessToken 저장됨: $accessToken")
                } else {
                    Log.w(TAG, "AccessToken 추출 실패")
                }

                Log.d(TAG, "basicLogin - 로그인 성공, UserId: ${loginResponse.userId}")
                Log.d(TAG, "basicLogin - 토큰은 Cookie에 자동 저장됨")

                Result.success(loginResponse.userId)
            } else {
                Log.w(TAG, "basicLogin - 토큰 저장 실패")
                Result.failure(Exception("로그인 실패"))
            }

        } catch (e: Exception) {
            Log.e(TAG, "basicLogin - 예외 발생: ${e.message}")
            Result.failure(e)
        }
    }

    // access_token 추출
    private fun extractAccessToken(setCookieHeaders: List<String>): String? {
        return setCookieHeaders
            .firstOrNull { it.startsWith("access_token=") }
            ?.substringAfter("access_token=")
            ?.substringBefore(";")
    }

    // refresh_token 추출
    private fun extractRefreshToken(setCookieHeaders: List<String>): String? {
        return setCookieHeaders
            .firstOrNull { it.startsWith("refresh_token=") }
            ?.substringAfter("refresh_token=")
            ?.substringBefore(";")
    }

    companion object {
        private const val TAG = "AuthRepositoryImpl"
    }

    override suspend fun reissueToken(): Result<Unit> {
        return try {
            val response = authApi.reissueToken()

            if (response.isSuccessful && response.body()?.success == true) {
                // Cookie는 PersistentCookieJar가 자동으로 새 토큰들로 업데이트함
                Log.d(TAG, "reissueToken - 토큰 재발급 성공, 새 토큰은 Cookie에 자동 저장됨")
                
                Result.success(Unit)
            } else {
                Result.failure(Exception("토큰 재발급 실패 - success: ${response.body()?.success}, code: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            val response = authApi.signOut()

            if(response.body()?.success == true){
                Log.d(TAG, "signOut - 로그아웃 성공")
                
                // 로컬 데이터 정리
                userDataManager.clearKey()
                userDataManager.clearMemberId()
                
                // 쿠키 정리 (access_token, refresh_token 등)
                if (cookieJar is PersistentCookieJar) {
                    cookieJar.clear()
                    Log.d(TAG, "signOut - 쿠키 정리 완료")
                }
                
                Result.success(Unit)
            } else {
                Log.w(TAG, "signOut - 로그아웃 실패")
                Result.failure(Exception("로그아웃 실패"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}