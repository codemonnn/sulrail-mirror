package com.codemon.sulrail.presentation.ui.screen.chat

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.remote.dto.chat.ChatRoomResponse
import com.codemon.sulrail.data.remote.dto.chat.toDomain
import com.codemon.sulrail.data.remote.websocket.StompManager
import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class ChatRoomViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _chatRoomId: Long = savedStateHandle["chatRoomId"]
        ?: throw IllegalArgumentException("chatRoomId is required")

    val chatRoomId: Long get() = _chatRoomId

    private val _uiState = MutableStateFlow(ChatRoomUiState())
    val uiState: StateFlow<ChatRoomUiState> = _uiState

    private var oldestSentAt: LocalDateTime? = null

    init {
        Log.d("ChatRoomViewModel", "chatRoomId: $chatRoomId")

        // 목록 화면에서 넘겨준 프리뷰 메타(있으면 먼저 뿌림)
        savedStateHandle.get<String?>("roomTitle")?.let { preTitle ->
            _uiState.update { it.copy(title = preTitle) }
        }
        savedStateHandle.get<String?>("roomImageUrl")?.let { preImage ->
            _uiState.update { it.copy(imageUrl = preImage) }
        }

        // 초기 로딩
        loadRoomDetail(_chatRoomId)
        loadInitialMessages(_chatRoomId)
    }

    fun loadInitialMessages(chatRoomId: Long) = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        runCatching {
            chatRepository.getMessages(
                chatRoomId = chatRoomId,
                lastSentAt = null, // 최신부터
                size = 30
            )
        }.onSuccess { res ->
            val initial = res.messages.map { it.toDomain() }

            oldestSentAt = initial.lastOrNull()?.sentAt
            _uiState.update {
                it.copy(
                    messages = initial,
                    hasNext = res.hasNext,   // 서버 값 사용
                    isLoading = false
                )
            }
        }.onFailure { e ->
            _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
        }
    }

    fun loadMoreOlder(chatRoomId: Long) = viewModelScope.launch {
        val start = uiState.value
        if (start.isPaging || !start.hasNext) return@launch
        _uiState.update { it.copy(isPaging = true, errorMessage = null) }

        runCatching {
            chatRepository.getMessages(
                chatRoomId = chatRoomId,
                lastSentAt = oldestSentAt, // 커서 기준
                size = 30
            )
        }.onSuccess { res ->
            val newPage = res.messages.map { it.toDomain() }

            if (newPage.isNotEmpty()) {
                oldestSentAt = newPage.last().sentAt
            }
            _uiState.update { prev ->
                val merged = (newPage + prev.messages)
                    .distinctBy { m -> m.id ?: "${m.sentAt}_${m.senderId}" }
                prev.copy(
                    messages = merged,
                    hasNext = res.hasNext,   // 서버 값 사용
                    isPaging = false
                )
            }
        }.onFailure { e ->
            _uiState.update { it.copy(isPaging = false, errorMessage = e.message) }
        }
    }

    fun addSocketMessage(socketMessage: StompManager.ChatSocketResponse) {
        // 소켓 메시지 → Domain 변환 후 tail 추가
        val domain = ChatMessage(
            id = System.currentTimeMillis(),
            content = socketMessage.content.orEmpty(),
            sentAt = LocalDateTime.parse(socketMessage.sentAt),
            senderId = socketMessage.senderId,
            messageType = socketMessage.type
        )
        _uiState.update { it.copy(messages = it.messages + domain) }
    }

    fun loadRoomDetail(chatRoomId: Long) = viewModelScope.launch {
        runCatching {
            chatRepository.getChatRoomDetail(chatRoomId)
        }.onSuccess { res ->
            _uiState.update { prev ->
                prev.copy(
                    title = res.title,
                    imageUrl = res.image,
                    type = res.type,
                    planStartDate = LocalDate.parse(res.startDate),
                    planEndDate = LocalDate.parse(res.endDate),
                    hasAddedToPlan = res.isScheduled,
                    hasReviewedCompanion = res.isReviewed,
                    isHost = res.isHost,
                    participants = res.participants
                        .map { it.toChatParticipant() }
                        .associateBy { it.id }
                )
            }
        }.onFailure { e ->
            _uiState.update { it.copy(errorMessage = e.message) }
        }
    }


    // ---------------------------
    // 이하 버튼 액션 (서버 연동 TODO 자리)
    // ---------------------------

    // 동행 수락
    fun acceptCompanion() {
        viewModelScope.launch {
            try {
                // chatRepository.acceptCompanion(chatRoomId)
                _uiState.update { it.copy(hasAcceptedCompanion = true) }
            } catch (e: Exception) {
                Log.e("ChatRoomViewModel", "동행 수락 실패: ${e.message}", e)
            }
        }
    }

    // 내 계획에 추가
    fun addRoomPlanToMyPlan() {
        viewModelScope.launch {
            try {
                // chatRepository.addRoomPlanToMyPlan(chatRoomId)
                _uiState.update { it.copy(hasAddedToPlan = true) }
            } catch (e: Exception) {
                Log.e("ChatRoomViewModel", "계획 추가 실패: ${e.message}", e)
            }
        }
    }

    // 동행인 리뷰 완료 처리
    fun markReviewedCompanion() {
        viewModelScope.launch {
            try {
                // chatRepository.markReviewedCompanion(chatRoomId)
                _uiState.update { it.copy(hasReviewedCompanion = true) }
            } catch (e: Exception) {
                Log.e("ChatRoomViewModel", "리뷰 처리 실패: ${e.message}", e)
            }
        }
    }
}
