package com.codemon.sulrail.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.codemon.sulrail.data.local.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TokenViewModel @Inject constructor(
    val tokenManager: TokenManager
) : ViewModel()
