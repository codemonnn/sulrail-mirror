package com.codemon.sulrail.presentation.ui.screen.place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.usecase.schedule.CreateCustomPlanUseCase
import com.codemon.sulrail.domain.entity.schedule.plan.CustomPlanCreate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class PersonalPlaceViewModel @Inject constructor(
    private val createCustomPlanUseCase: CreateCustomPlanUseCase
) : ViewModel() {
    
    private var scheduleId: Long = 0L
    private var date: String = ""
    private var dayIndex: Int = 0
    
    private val _uiState = MutableStateFlow(PersonalPlaceUiState())
    val uiState: StateFlow<PersonalPlaceUiState> = _uiState.asStateFlow()
    
    fun updateAddress(address: String) {
        _uiState.value = _uiState.value.copy(
            address = address,
            addressError = null
        )
    }
    
    fun updatePlaceName(placeName: String) {
        _uiState.value = _uiState.value.copy(
            placeName = placeName,
            placeNameError = null
        )
    }
    
    fun updateDescription(description: String) {
        // 설명은 100자로 제한
        val limitedDescription = if (description.length > 100) {
            description.substring(0, 100)
        } else {
            description
        }
        _uiState.value = _uiState.value.copy(description = limitedDescription)
    }
    
    fun setScheduleInfo(scheduleId: Long, date: String, dayIndex: Int) {
        this.scheduleId = scheduleId
        this.date = date
        this.dayIndex = dayIndex
    }
    
    fun createCustomPlan() {
        if (!validateInputs()) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            try {
                val currentState = _uiState.value
                val customPlanCreate = CustomPlanCreate(
                    scheduleId = scheduleId,
                    date = LocalDate.parse(date),
                    startTime = null, // 시작 시간은 옵션널
                    title = currentState.placeName,
                    content = currentState.description.takeIf { it.isNotBlank() },
                    address = currentState.address.takeIf { it.isNotBlank() }
                )

                // 백그라운드에서 API 호출 실행
                val result = createCustomPlanUseCase(customPlanCreate)
                result.fold(
                    onSuccess = {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isSuccess = true
                        )
                    },
                    onFailure = { exception ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "커스텀 플랜 생성 중 오류가 발생했습니다."
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "커스텀 플랜 생성 중 오류가 발생했습니다."
                )
            }
        }
    }
    
    private fun validateInputs(): Boolean {
        val currentState = _uiState.value
        var hasError = false
        
        val addressError = if (currentState.address.isBlank()) {
            hasError = true
            R.string.error_input_address
        } else null
        
        val placeNameError = if (currentState.placeName.isBlank()) {
            hasError = true
            R.string.error_input_place_name
        } else null
        
        _uiState.value = currentState.copy(
            addressError = addressError,
            placeNameError = placeNameError
        )
        
        return !hasError
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
    
    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }
}