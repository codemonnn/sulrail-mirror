package com.codemon.sulrail.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.codemon.sulrail.data.local.UserDataManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class UserDataViewModel @Inject constructor(
    val userDataManager: UserDataManager
) : ViewModel()
