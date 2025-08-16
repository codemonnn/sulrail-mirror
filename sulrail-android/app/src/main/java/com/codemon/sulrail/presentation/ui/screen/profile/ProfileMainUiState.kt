package com.codemon.sulrail.presentation.ui.screen.profile

import com.codemon.sulrail.domain.entity.member.MemberInfo

data class ProfileMainUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val memberInfo: MemberInfo,
    val isLogoutLoading: Boolean = false,
    val isLoggedOut: Boolean = false
)