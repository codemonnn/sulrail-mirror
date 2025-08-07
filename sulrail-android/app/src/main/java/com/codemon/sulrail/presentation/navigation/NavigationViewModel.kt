package com.codemon.sulrail.presentation.navigation

import androidx.lifecycle.ViewModel
import com.codemon.sulrail.data.auth.AuthEventManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NavigationViewModel @Inject constructor(
    val authEventManager: AuthEventManager
) : ViewModel()