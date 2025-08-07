package com.codemon.sulrail.data.repository

import android.util.Log
import com.codemon.sulrail.data.local.UserDataManager
import com.codemon.sulrail.data.remote.api.AuthApi
import com.codemon.sulrail.data.local.TokenManager
import com.codemon.sulrail.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val userDataManager: UserDataManager,
) : AuthRepository {

    override suspend fun basicLogin(username: String, password: String): Result<Long> {
        return try {
            val response = authApi.basicLogin(username, password)

            val userId = response.body()?.userId
            val setCookieHeaders = response.headers().values("Set-Cookie")

                // 사용자 ID만 별도 저장
                userDataManager.saveMemberId(loginResponse.userId)
                
                Log.d(TAG, "basicLogin - 로그인 성공, UserId: ${loginResponse.userId}")
                Log.d(TAG, "basicLogin - 토큰은 Cookie에 자동 저장됨")
                
                Result.success(Unit)
            } else {
                Log.w(TAG, "basicLogin - 토큰 저장 실패. accessToken: $accessToken, refreshToken: $refreshToken")
            }

            if (response.isSuccessful && userId != null) {
                Log.d(TAG, "basicLogin - 로그인 성공, userId: $userId")
                Result.success(userId)
            } else {
                Log.e(TAG, "basicLogin - 로그인 실패")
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
            // 서버 로그아웃 구현 전, 무조건 성공 로직

            userDataManager.clearKey()
            userDataManager.clearMemberId()

            Log.d(TAG, "signOut - 로그아웃 성공")
            Log.d(TAG, "signOut - Cookie는 서버에서 만료, 로컬 정보 삭제 완료")

            Result.success(Unit)

//            val response = authApi.signOut()
//
//            if (response.isSuccessful && response.body()?.success == true) {
//                // 로컬 데이터 삭제
//                userDataManager.clearKey()
//                userDataManager.clearMemberId()
//
//                Log.d(TAG, "signOut - 로그아웃 성공")
//                Log.d(TAG, "signOut - Cookie는 서버에서 만료, 로컬 정보 삭제 완료")
//
//                Result.success(Unit)
//            } else {
//                Result.failure(Exception("로그아웃 실패 - success: ${response.body()?.success}, code: ${response.code()}"))
//            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}