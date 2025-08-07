package com.codemon.sulrail.data.auth

import android.util.Log
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthTokenManager @Inject constructor() {
    
    private val refreshMutex = Mutex()
    private var isRefreshing = false
    
    companion object {
        private const val TAG = "AuthTokenManager"
    }
    
    /**
     * 토큰 갱신이 현재 진행 중인지 확인
     */
    fun isTokenRefreshing(): Boolean = isRefreshing
    
    /**
     * 토큰 갱신 시작
     */
    suspend fun <T> executeTokenRefresh(refreshAction: suspend () -> T): T {
        return refreshMutex.withLock {
            isRefreshing = true
            try {
                Log.d(TAG, "토큰 갱신 시작")
                refreshAction()
            } finally {
                isRefreshing = false
                Log.d(TAG, "토큰 갱신 완료")
            }
        }
    }
    
    /**
     * 동시 요청들이 토큰 갱신을 기다릴 때 사용
     */
    suspend fun waitForTokenRefresh() {
        refreshMutex.withLock {
            // 토큰 갱신이 완료될 때까지 대기
            Log.d(TAG, "토큰 갱신 대기 완료")
        }
    }
}