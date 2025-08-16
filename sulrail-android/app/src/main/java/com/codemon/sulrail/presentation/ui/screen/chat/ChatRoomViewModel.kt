package com.codemon.sulrail.presentation.ui.screen.chat

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.remote.dto.chat.toDomain
import com.codemon.sulrail.data.mapper.ChatMapper.toDomain as toDetailDomain
import com.codemon.sulrail.data.remote.websocket.StompManager
import com.codemon.sulrail.domain.chat.usecase.GetInitialMessagesUseCase
import com.codemon.sulrail.domain.chat.usecase.GetOlderMessagesUseCase
import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.domain.repository.ChatRepository
import com.codemon.sulrail.domain.usecase.chat.LeaveChatRoomUseCase
import com.codemon.sulrail.domain.usecase.chat.RenameChatRoomUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class ChatRoomViewModel @Inject constructor(
    private val getInitialMessages: GetInitialMessagesUseCase,
    private val getOlderMessages: GetOlderMessagesUseCase,
    private val chatRepository: ChatRepository,
    private val renameChatRoomTitle: RenameChatRoomUseCase,
    private val leaveChatRoomUseCase: LeaveChatRoomUseCase,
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

    // 이벤트 표시
    sealed interface UiEvent {
        data object LeaveSuccess : UiEvent
        data object RenameSuccess : UiEvent
        data class ShowToast(val message: String) : UiEvent
    }
    private val _event = Channel<UiEvent>(Channel.BUFFERED)
    val event = _event.receiveAsFlow()



    fun loadInitialMessages(chatRoomId: Long) = viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        runCatching {
            getInitialMessages(chatRoomId, size = 30)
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
            getOlderMessages(chatRoomId, oldestSentAt, size = 30)
        }.onSuccess { res ->
            val newPage = res.messages.map { it.toDomain() }

            if (newPage.isNotEmpty()) {
                oldestSentAt = newPage.last().sentAt
            }
            _uiState.update { prev ->
                val merged = (newPage + prev.messages)
                    .distinctBy { m -> m.id }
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
            chatRepository.getChatRoomDetail(chatRoomId).toDetailDomain()
        }.onSuccess { detail  ->
            _uiState.update { prev ->
                prev.copy(
                    title = detail.roomTitle,
                    recruitTitle =  detail.mateRecruitment.title,
                    imageUrl = detail.mateRecruitment.image,
                    type = detail.type,
                    planStartDate = detail.mateRecruitment.startDate,
                    planEndDate = detail.mateRecruitment.endDate,
                    hasScheduled = detail.isScheduled,
                    hasReviewed = detail.isReviewed,
                    hasAccepted = detail.isAccept,
                    isHost = detail.isHost,
                    mateRecruitmentId = detail.mateRecruitment.id,
                    participants = detail.participants
                        .associateBy { it.id }
                )
            }
        }.onFailure { e ->
            _uiState.update { it.copy(errorMessage = e.message) }
        }
    }

    // 동행 수락
    fun acceptCompanion(mateId: Long) {
        viewModelScope.launch {
            val mateRecruitmentId = uiState.value.mateRecruitmentId ?: run {
                _event.send(UiEvent.ShowToast("동행 정보가 없습니다."))
                return@launch
            }
            runCatching {
                chatRepository.addMateParticipant(mateRecruitmentId, mateId)
            }.onSuccess { result ->
                result.onSuccess { mateChatRoomId ->

                    _uiState.update { it.copy(hasAccepted = true) }

                    loadRoomDetail(chatRoomId)
                    _event.send(UiEvent.ShowToast("요청을 수락했어요."))
                    Log.d("ChatRoomViewModel", "mateChatRoomId=$mateChatRoomId")
                }.onFailure { err ->
                    _event.send(UiEvent.ShowToast("수락에 실패했어요: ${err.message}"))
                }
            }.onFailure { e ->
                _event.send(UiEvent.ShowToast("수락 중 오류: ${e.message}"))
            }
        }
    }

    // TODO
    // 내 계획에 추가
    fun addRoomPlanToMyPlan() {
        viewModelScope.launch {
            try {
                // chatRepository.addRoomPlanToMyPlan(chatRoomId)
                _uiState.update { it.copy(hasScheduled = true) }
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
                _uiState.update { it.copy(hasReviewed = true) }
            } catch (e: Exception) {
                Log.e("ChatRoomViewModel", "리뷰 처리 실패: ${e.message}", e)
            }
        }
    }

    // 채팅방 이름 변경
    fun renameTitle(newTitle: String) = viewModelScope.launch {
        val title = newTitle.trim()
        if (title.isEmpty()) {
            _event.send(UiEvent.ShowToast("이름을 입력해 주세요"))
            return@launch
        }

        val prev = uiState.value.title
        if (prev == title) {
            // 동일한 이름이면 서버 호출 없이 성공 처리만 해도 됨
            _event.send(UiEvent.RenameSuccess)
            return@launch
        }

        _uiState.update { it.copy(title = title, isRenaming = true, errorMessage = null) }

        runCatching {
            val res = renameChatRoomTitle(chatRoomId, title)
            res.success
        }.onSuccess { ok ->
            if (ok) {
                _event.send(UiEvent.RenameSuccess)
            } else {
                _uiState.update { it.copy(title = prev, errorMessage = "채팅방 이름 변경 실패") }
                _event.send(UiEvent.ShowToast("채팅방 이름 변경에 실패했습니다."))
            }
        }.onFailure { e ->
            _uiState.update { it.copy(title = prev, errorMessage = e.message ?: "네트워크 오류") }
            _event.send(UiEvent.ShowToast("오류가 발생했습니다: ${e.message ?: "네트워크 오류"}"))
        }

        _uiState.update { it.copy(isRenaming = false) }
    }

    // 채팅방 나가기
    fun leaveChatRoom(id: Long = chatRoomId) = viewModelScope.launch {
        if (id <= 0) {
            _event.send(UiEvent.ShowToast("채팅방 정보가 올바르지 않습니다."))
            return@launch
        }

        // 호스트는 나갈 수 없음 (방어 로직)
        if (uiState.value.isHost) {
            _event.send(UiEvent.ShowToast("호스트는 채팅방을 나갈 수 없습니다."))
            return@launch
        }

        // 진행 상태 on
        _uiState.update { it.copy(isLeaving = true, errorMessage = null) }

        runCatching {
            chatRepository.leaveChatRoom(id)
        }.onSuccess { res ->
            if (res.success) {
                _event.send(UiEvent.LeaveSuccess)
            } else {
                _uiState.update { it.copy(errorMessage = "채팅방 나가기에 실패했습니다.") }
            }
        }.onFailure { e ->
            _uiState.update { it.copy(errorMessage = e.message ?: "네트워크 오류가 발생했습니다.") }
        }

        // 진행 상태 off
        _uiState.update { it.copy(isLeaving = false) }
    }

}
