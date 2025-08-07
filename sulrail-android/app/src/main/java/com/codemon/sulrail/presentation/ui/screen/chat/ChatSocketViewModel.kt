package com.codemon.sulrail.presentation.ui.screen.chat

import android.util.Log
import androidx.lifecycle.ViewModel
import com.codemon.sulrail.data.remote.websocket.StompManager
import com.codemon.sulrail.data.remote.websocket.StompManager.ChatSocketResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ChatSocketViewModel @Inject constructor() : ViewModel() {

    private val stompManager = StompManager()

    private val _messages = MutableStateFlow<List<ChatSocketResponse>>(emptyList())
    val messages: StateFlow<List<ChatSocketResponse>> = _messages

    /**
     * 앱 로그인 시 호출 → 소켓 연결 시작
     */
    fun connectSocket(
        token: String,
        onConnected: () -> Unit = {},
        onError: (Throwable) -> Unit = {}
    ) {
        stompManager.connect(token, onConnected, onError)
    }

    /**
     * 앱 로그아웃 시 호출 → 소켓 연결 해제
     */
    fun disconnectSocket() {
        stompManager.disconnect()
    }

    /**
     * 채팅방 입장 시 호출 → 해당 방 구독 시작
     */
    fun subscribeToChatRoom(
        roomId: Long,
        onMessageReceived: (ChatSocketResponse) -> Unit
    ) {
        Log.d("STOMP", "subscribeToChatRoom() 호출됨")
        stompManager.safeSubscribe(roomId) { socketMessage ->
            onMessageReceived(socketMessage)
        }
    }


    /**
     * 채팅 메시지 전송
     */
    fun sendMessage(roomId: Long, content: String) {
        stompManager.sendMessage(roomId, content)
    }
}
