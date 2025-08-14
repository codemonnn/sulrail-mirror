package com.codemon.sulrail.presentation.ui.screen.mate

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.local.UserDataManager
import com.codemon.sulrail.domain.usecase.chat.ApplyMateRecruitmentUseCase
import com.codemon.sulrail.domain.usecase.mate.CreateBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.DeleteBookmarkUseCase
import com.codemon.sulrail.domain.usecase.mate.GetMateRecruitmentDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getMateRecruitmentDetailUseCase: GetMateRecruitmentDetailUseCase,
    private val createBookmarkUseCase: CreateBookmarkUseCase,
    private val deleteBookmarkUseCase: DeleteBookmarkUseCase,
    private val applyMateRecruitmentUseCase: ApplyMateRecruitmentUseCase,
    private val userDataManager: UserDataManager
) : ViewModel() {

    private val mateRecruitmentId: Long = savedStateHandle.get<Long>("mateRecruitmentId") ?: 0L
    
    private val _uiState = MutableStateFlow(MateDetailUiState(
        mateRecruitmentId = mateRecruitmentId
    ))
    val uiState: StateFlow<MateDetailUiState> = _uiState.asStateFlow()

    init {
        loadMateDetail()
    }

    private fun loadMateDetail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            getMateRecruitmentDetailUseCase(mateRecruitmentId)
                .onSuccess { detail ->
                    // 현재 로그인된 사용자의 memberId 가져오기
                    val currentMemberId = userDataManager.getMemberId()
                    
                    // 호스트 여부 확인
                    val isCurrentUserHost = currentMemberId != null && detail.host.id == currentMemberId
                    
                    // 게스트 여부 확인 (게스트 목록에 포함되어 있는지)
                    val isCurrentUserGuest = currentMemberId != null && 
                        detail.guests.any { it.id == currentMemberId }
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        mateDetail = detail,
                        isHost = isCurrentUserHost,
                        isGuest = isCurrentUserGuest,
                        isApplied = detail.isApplied
                    )
                }
                .onFailure { error ->
                    Log.d("MateDetailViewModel", "loadMateDetail: ${error.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "동행 상세 정보를 불러오는 중 오류가 발생했습니다."
                    )
                }
        }
    }

    fun toggleBookmark() {
        val currentDetail = _uiState.value.mateDetail ?: return

        viewModelScope.launch {
            if (currentDetail.bookmark) {
                deleteBookmarkUseCase(mateRecruitmentId)
                    .onSuccess {
                        _uiState.value = _uiState.value.copy(
                            mateDetail = currentDetail.copy(bookmark = false)
                        )
                    }
                    .onFailure {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "북마크 제거 중 오류가 발생했습니다."
                        )
                    }
            } else {
                createBookmarkUseCase(mateRecruitmentId)
                    .onSuccess {
                        _uiState.value = _uiState.value.copy(
                            mateDetail = currentDetail.copy(bookmark = true)
                        )
                    }
                    .onFailure {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "북마크 추가 중 오류가 발생했습니다."
                        )
                    }
            }
        }
    }

    fun joinMateRecruitment() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isJoining = true, errorMessage = null, isJoinSuccess = false)
            
            applyMateRecruitmentUseCase(mateRecruitmentId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isJoining = false,
                        isJoinSuccess = true,
                        chatRoomId = it
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isJoining = false,
                        errorMessage = error.message ?: "동행 참여 중 오류가 발생했습니다."
                    )
                }
        }
    }
    
    fun clearJoinSuccess() {
        _uiState.value = _uiState.value.copy(isJoinSuccess = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}