package com.codemon.sulrail.presentation.ui.screen.place

data class PlaceSearchUiState(
    val searchText: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSearching: Boolean = false

    // TODO-jh: 검색 결과 추가 예정
)