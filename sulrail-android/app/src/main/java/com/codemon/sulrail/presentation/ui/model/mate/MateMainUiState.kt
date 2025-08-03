package com.codemon.sulrail.presentation.ui.model.mate

data class MateMainUiState(
    val isLoading: Boolean = false,
    val searchText: String = "",
    val mates: List<MateSummaryData> = emptyList(),
    val errorMessage: String? = null,
    val isFilterDrawerOpen: Boolean = false,
    val filterState: MateFilterState = MateFilterState()
)