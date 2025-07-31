package com.codemon.sulrail.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.data.local.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TokenManagerViewModel @Inject constructor(
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _key = MutableStateFlow<String?>(null)
    val key: StateFlow<String?> = _key

    fun saveKey(value: String) {
        viewModelScope.launch {
            tokenManager.saveKey(value)
            _key.value = value
        }
    }

    fun loadKey() {
        viewModelScope.launch {
            _key.value = tokenManager.getKey().firstOrNull()
        }
    }

    fun clearKey() {
        viewModelScope.launch {
            tokenManager.clearTokens()
            _key.value = null
        }
    }
}