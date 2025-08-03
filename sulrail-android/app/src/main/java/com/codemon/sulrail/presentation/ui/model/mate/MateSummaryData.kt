package com.codemon.sulrail.presentation.ui.model.mate

data class MateSummaryData(
    val recruitmentId: String,
    val title: String,
    val period: String,
    val gender: String,
    val isLiked: Boolean,
    val imageRes: Int = com.codemon.sulrail.R.drawable.logo
)