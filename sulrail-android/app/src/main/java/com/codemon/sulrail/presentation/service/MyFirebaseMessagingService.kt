package com.codemon.sulrail.presentation.service

import android.util.Log
import com.codemon.sulrail.domain.usecase.member.RegisterFcmTokenUseCase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var registerFcmTokenUseCase: RegisterFcmTokenUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "MyFirebaseMessagingService"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "새로운 FCM 토큰: $token")

        // 새 토큰을 서버에 등록
        serviceScope.launch {
            registerFcmTokenUseCase(token)
                .onSuccess {
                    Log.d(TAG, "FCM 토큰 등록 성공")
                }
                .onFailure { exception ->
                    Log.e(TAG, "FCM 토큰 등록 실패", exception)
                }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "포그라운드에서 FCM 메시지 수신: ${remoteMessage.from}")
        
        // 메시지 내용 로그
        remoteMessage.notification?.let { notification ->
            Log.d(TAG, "제목: ${notification.title}")
            Log.d(TAG, "내용: ${notification.body}")
        }
        
        // 데이터 로그
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "데이터: ${remoteMessage.data}")
        }
        
        // TODO: 채팅 안 읽은 메시지 개수 처리
    }
}