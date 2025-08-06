package com.codemon.sulrail.data.repository

import android.util.Log
import com.codemon.sulrail.data.local.TokenManager
import com.codemon.sulrail.data.remote.api.AuthApi
import com.codemon.sulrail.data.remote.dto.member.BasicLoginRequestDTO
import com.codemon.sulrail.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager,
) : AuthRepository {
    
    companion object {
        private const val TAG = "AuthRepositoryImpl"
    }

    override suspend fun basicLogin(username: String, password: String): Result<Unit> {
        return try {
            val request = BasicLoginRequestDTO(username, password)
//            val response = authApi.basicLogin(request)
            val response = authApi.basicLogin(username, password)

            if (response.isSuccessful && response.body()?.success == true) {
                val loginResponse = response.body()!!

                // 사용자 ID만 별도 저장 (UI 표시용)
                tokenManager.saveMemberId(loginResponse.userId)
                
                Log.d(TAG, "basicLogin - 로그인 성공, UserId: ${loginResponse.userId}")
                Log.d(TAG, "basicLogin - 토큰은 Cookie에 자동 저장됨")
                
                Result.success(Unit)
            } else {
                val errorMsg = "로그인 실패 - success: ${response.body()?.success}, code: ${response.code()}"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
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

            if (response.isSuccessful && response.body()?.success == true) {
                // 로컬 사용자 정보만 정리 (Cookie는 서버가 만료시킴)
                tokenManager.clearTokens()

                Log.d(TAG, "signOut - 로그아웃 성공")
                Log.d(TAG, "signOut - Cookie는 서버에서 만료, 로컬 정보는 삭제 완료")

                Result.success(Unit)
            } else {
                Result.failure(Exception("로그아웃 실패 - success: ${response.body()?.success}, code: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}