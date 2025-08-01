package com.codemon.sulrail.presentation.ui.screen.place

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PersonalPlaceViewModel @Inject constructor(
    // TODO-jh: Repository 의존성 추가 예정
) : ViewModel() {
    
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
        _uiState.value = _uiState.value.copy(description = description)
    }
    
    fun savePersonalPlace() {
        if (!validateInputs()) return
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            try {
                // TODO-jh: 실제 저장 로직 구현 예정
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSuccess = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "장소 저장 중 오류가 발생했습니다."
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