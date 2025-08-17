package com.codemon.sulrail.presentation.service

import android.util.Log
import com.codemon.sulrail.data.auth.FcmEvent
import com.codemon.sulrail.data.auth.FcmEventManager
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

    @Inject
    lateinit var fcmEventManager: FcmEventManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "MyFirebaseMessagingService"
    }

    // 최근 처리한 메시지 ID를 보관하여 짧은 시간 중복 수신 무시
    private val recentIds = object : LinkedHashMap<String, Long>(128, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>?): Boolean {
            return this.size > 128
        }
    }

    private fun isDuplicate(messageId: String?, sentTime: Long): Boolean {
        if (messageId.isNullOrBlank()) return false
        val now = System.currentTimeMillis()
        synchronized(recentIds) {
            val last = recentIds[messageId]
            if (last != null && (now - last) < 5_000) return true // 5초 이내 동일 ID 무시
            recentIds[messageId] = now
        }
        return false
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

        val data = remoteMessage.data

        // 고유 메시지 ID 확보
        val messageId = remoteMessage.messageId
            ?: remoteMessage.data["messageId"]
            ?: buildString {
                append(remoteMessage.data["roomId"])
                append(":")
                append(remoteMessage.data["content"])
                append(":")
                append(remoteMessage.sentTime)
            }

        if (isDuplicate(messageId, remoteMessage.sentTime)) {
            Log.d(TAG, "중복 수신 무시: $messageId")
            return
        }

        val type = remoteMessage.data["type"] ?: "MESSAGE"
        val roomId = remoteMessage.data["roomId"]?.toLongOrNull()
        val content = remoteMessage.data["content"]

        val sentAtFromData: Long? = runCatching {
            data["sentAt"]?.let { raw ->
                raw.toLongOrNull() ?:  // epochMillis
                java.time.Instant.parse(raw).toEpochMilli() // ISO-8601
            }
        }.getOrNull()

        val fallback = if (remoteMessage.sentTime > 0) {
            remoteMessage.sentTime
        } else {
            System.currentTimeMillis()
        }
        val sentAtMillis = sentAtFromData ?: fallback

        Log.d("FCM", "emit from pid=${android.os.Process.myPid()} fcmEventManager=${System.identityHashCode(fcmEventManager)}")

        // 앱 측으로 수신 이벤트 브로드캐스트 → 로비 새로고침/뱃지 갱신 트리거
        fcmEventManager.emit(
            FcmEvent(
                roomId = roomId,
                type = type,
                content = content,
                sentAt = sentAtMillis
            )
        )
    }
}