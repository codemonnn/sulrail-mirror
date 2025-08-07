package com.codemon.sulrail.data.remote.websocket

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.gson.Gson
import io.reactivex.disposables.Disposable
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import ua.naiksoftware.stomp.Stomp
import ua.naiksoftware.stomp.StompClient
import ua.naiksoftware.stomp.dto.LifecycleEvent
import ua.naiksoftware.stomp.dto.StompHeader

class StompManager(
    private val wssUrl: String = "wss://i13d105.p.ssafy.io/ws-connect"
) {

    private val gson = Gson()
    private var stompClient: StompClient? = null
    private var topicDisposables: MutableMap<String, Disposable> = mutableMapOf()
    private var lifecycleDisposable: Disposable? = null
    private var sendDisposable: Disposable? = null

    fun connect(
        token: String,
        onConnected: () -> Unit,
        onError: (Throwable) -> Unit = {}
    ) {
        if (stompClient?.isConnected == true) return

        val loggingInterceptor = HttpLoggingInterceptor { message ->
            Log.d("WEBSOCKET_HTTP", message)
        }.apply {
            level = HttpLoggingInterceptor.Level.HEADERS
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()

        val stompHeaders = listOf(
            StompHeader("accept-version", "1.2"),
            StompHeader("host", "localhost"),
            StompHeader("heart-beat", "10000,10000"),
            StompHeader("access_token", token)
        )

        stompClient = Stomp.over(
            Stomp.ConnectionProvider.OKHTTP,
            wssUrl,
            null,
            okHttpClient
        )

        lifecycleDisposable = stompClient?.lifecycle()?.subscribe { event ->
            when (event.type) {
                LifecycleEvent.Type.OPENED -> {
                    Log.d("STOMP", "WebSocket 연결됨")
                }
                LifecycleEvent.Type.ERROR -> {
                    Log.e("STOMP", "WebSocket 오류", event.exception)
                    onError(event.exception)
                }
                LifecycleEvent.Type.CLOSED -> {
                    Log.d("STOMP", "WebSocket 종료")
                }
                LifecycleEvent.Type.FAILED_SERVER_HEARTBEAT -> {
                    Log.e("STOMP", "서버 heartbeat 실패")
                }
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            Log.d("STOMP", "fallback: onConnected() 호출")
            onConnected()
        }, 300)

        Log.d("STOMP", "WebSocket baseUrl: $wssUrl")

        stompClient?.connect(stompHeaders)
    }

    fun disconnect() {
        topicDisposables.values.forEach { it.dispose() }
        topicDisposables.clear()
        stompClient?.disconnect()
        stompClient = null
        Log.d("STOMP", "WebSocket 연결 해제됨")
    }

//    fun subscribe(
//        roomId: Long,
//        onMessageReceived: (ChatSocketResponse) -> Unit
//    ) {
//        val topicPath = "/subscriber/chat.$roomId"
//
//        Log.d("STOMP", "구독 시도: $topicPath")
//
//        if (stompClient == null) {
//            Log.w("STOMP", "구독 실패: stompClient == null")
//            return
//        }
//        if (!stompClient!!.isConnected) {
//            Log.w("STOMP", "구독 실패: stompClient 연결 안됨")
//            return
//        }
//        if (topicDisposables.containsKey(topicPath)) {
//            Log.w("STOMP", "구독 스킵: 이미 구독된 topic")
//            return
//        }
//
//        val disposable = stompClient!!
//            .topic(topicPath)
//            .subscribe { topicMessage ->
//                val json = topicMessage.payload
//                Log.d("STOMP", "받은 메시지: $json")
//
//                val message = gson.fromJson(json, ChatSocketResponse::class.java)
//                onMessageReceived(message)
//            }
//
//        topicDisposables[topicPath] = disposable
//        Log.d("STOMP", "구독 시작: $topicPath")
//    }

    fun safeSubscribe(
        roomId: Long,
        maxRetries: Int = 10,
        delayMillis: Long = 300,
        onMessageReceived: (ChatSocketResponse) -> Unit
    ) {
        Log.d("STOMP", "safeSubscribe() 시작됨")
        val topicPath = "/subscriber/chat.$roomId"

        fun trySubscribe(attempt: Int) {
            Log.d("STOMP", "trySubscribe() called - attempt: $attempt")

            if (stompClient?.isConnected == true) {
                if (topicDisposables.containsKey(topicPath)) {
                    Log.d("STOMP", "이미 구독된 topic: $topicPath")
                    return
                }

                val disposable = stompClient!!
                    .topic(topicPath)
                    .subscribe { topicMessage ->
                        val json = topicMessage.payload
                        Log.d("STOMP", "받은 메시지: $json")
                        val message = gson.fromJson(json, ChatSocketResponse::class.java)
                        onMessageReceived(message)
                    }

                topicDisposables[topicPath] = disposable
                Log.d("STOMP", "구독 성공: $topicPath")
            } else {
                if (attempt < maxRetries) {
                    Log.w("STOMP", "구독 재시도 ($attempt/$maxRetries)")
                    Handler(Looper.getMainLooper()).postDelayed({
                        trySubscribe(attempt + 1)
                    }, delayMillis)
                } else {
                    Log.e("STOMP", "구독 실패: 최대 재시도 초과")
                }
            }
        }

        trySubscribe(0)
    }




    fun sendMessage(roomId: Long, content: String) {
        val destination = "/publisher/chat.$roomId"
        val payload = gson.toJson(ChatSocketSendRequest(content))
        sendDisposable = stompClient?.send(destination, payload)?.subscribe({
            Log.d("STOMP", "메시지 전송 성공: $payload")
        }, {
            Log.e("STOMP", "메시지 전송 실패", it)
        })
    }

    data class ChatSocketSendRequest(
        val content: String
    )

    data class ChatSocketResponse(
        val type: String,
        val content: String?,
        val senderId: Long,
        val senderNickname: String,
        val sentAt: String
    )
}
