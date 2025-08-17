package com.codemon.sulrail.data.auth

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

data class FcmEvent(
    val roomId: Long?,
    val type: String,      // "MESSAGE" 등
    val content: String?,  // 미리보기 등에 활용 가능
    val sentAt: Long       // RemoteMessage.sentTime
)

@Singleton
class FcmEventManager @Inject constructor() {
    private val _events = MutableSharedFlow<FcmEvent>(
        replay = 0,
        extraBufferCapacity = 64
    )
    val events = _events.asSharedFlow()

    fun emit(event: FcmEvent) {
        _events.tryEmit(event)
    }
}
