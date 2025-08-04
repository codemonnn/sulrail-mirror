package com.codemon.sulrail.presentation.ui.screen.place

data class PersonalPlaceUiState(
    val address: String = "",
    val placeName: String = "",
    val description: String = "",
    val addressError: Int? = null,
    val placeNameError: Int? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)