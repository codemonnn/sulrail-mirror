package com.codemon.sulrail.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.codemon.sulrail.data.remote.dto.SignUpRequest
import java.io.File


@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _isIdAvailable = MutableStateFlow<Boolean?>(null)
    val isIdAvailable: StateFlow<Boolean?> = _isIdAvailable.asStateFlow()

    private val _isNicknameAvailable = MutableStateFlow<Boolean?>(null)
    val isNicknameAvailable: StateFlow<Boolean?> = _isNicknameAvailable.asStateFlow()

    private val _isCodeSent = MutableStateFlow<Boolean?>(null)

    private val _isCodeVerified = MutableStateFlow<Boolean?>(null)
    val isPhoneVerified: StateFlow<Boolean?> = _isCodeVerified.asStateFlow()

    private val _cachedKey = MutableStateFlow<String?>(null)
    val cachedKey: StateFlow<String?> = _cachedKey.asStateFlow()

    private val _signUpResult = MutableStateFlow<Boolean?>(null)
    val signUpResult: StateFlow<Boolean?> = _signUpResult.asStateFlow()

    fun checkUsernameUnique(username: String, key: String) {
        viewModelScope.launch {
            try {
                val result = userRepository.isUsernameUnique(username, key)
                _isIdAvailable.value = result
                if (result) {
                    _cachedKey.value = key
                }
            } catch (e: Exception) {
                _isIdAvailable.value = false
            }
        }
    }

    fun checkNicknameUnique(nickname: String) {
        viewModelScope.launch {
            try {
                val result = userRepository.isNicknameUnique(nickname)
                _isNicknameAvailable.value = result
            } catch (e: Exception) {
                _isNicknameAvailable.value = false
            }
        }
    }

    fun signUp(
        username: String,
        password: String,
        nickname: String,
        name: String,
        phoneNumber: String,
        gender: String,
        birthDate: String,
        mbti: String?,
        introduction: String?,
        profile: File?,
        key: String
    ) {
        viewModelScope.launch {
            val request = SignUpRequest(
                username = username,
                password = password,
                nickname = nickname,
                name = name,
                phone = phoneNumber,
                gender = gender,
                birthDate = birthDate,
                mbti = mbti,
                introduction = introduction,
                profile = profile,
                key = key
            )

            try {
                val result = userRepository.signUp(request, key)
                _signUpResult.value = result
            } catch (e: Exception) {
                _signUpResult.value = false
            }
        }
    }

    fun sendVerificationCode(phone: String) {
        viewModelScope.launch {
            try {
                val result = userRepository.sendAuthCode(phone)
                _isCodeSent.value = result

            } catch (e: Exception) {
                _isCodeSent.value = false
            }
        }
    }

//    for test
//        viewModelScope.launch {
//            _isCodeSent.value = true
//        }

    fun verifyCode(phone: String, code: String, username: String, password: String) {
        viewModelScope.launch {
            try {
                val result = userRepository.verifyAuthCode(phone, code, username, password)
                _isCodeVerified.value = result
            } catch (e: Exception) {
                _isCodeVerified.value = false
            }
        }
    }

//    for test
//        viewModelScope.launch {
//            _isCodeVerified.value = true
//        }

    fun resetIdAvailability() {
        _isIdAvailable.value = null
    }

    fun resetNicknameAvailability() {
        _isNicknameAvailable.value = null
    }
}
