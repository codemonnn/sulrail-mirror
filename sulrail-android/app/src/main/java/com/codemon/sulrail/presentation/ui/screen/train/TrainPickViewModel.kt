package com.codemon.sulrail.presentation.ui.screen.train

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

enum class TrainFilter {
    ALL, DIRECT, TRANSFER
}

data class TrainItemUi(
    val type: String,
    val time: String,
    val duration: String,
    val isDirect: Boolean,
    val isRecommended: Boolean = false
)

class TrainPickViewModel : ViewModel() {

    private val _isAiRecommended = MutableStateFlow(false)
    val isAiRecommended: StateFlow<Boolean> = _isAiRecommended

    private val _allTrains = MutableStateFlow<List<TrainItemUi>>(emptyList())
    private val _filter = MutableStateFlow(TrainFilter.ALL)

    val trainList: StateFlow<List<TrainItemUi>> = combine(_allTrains, _filter) { trains, filter ->
        when (filter) {
            TrainFilter.ALL -> trains
            TrainFilter.DIRECT -> trains.filter { it.isDirect }
            TrainFilter.TRANSFER -> trains.filter { !it.isDirect }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val recommendedTrains: StateFlow<List<TrainItemUi>> = _allTrains
        .map { list -> list.filter { it.isRecommended } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        refreshTrainList()
    }

    fun refreshTrainList() {
        _isAiRecommended.value = false
        _allTrains.value = listOf(
            TrainItemUi("KTX", "19:54 - 21:40", "1시간46분 (직통)", isDirect = true),
            TrainItemUi("KTX-ITX", "19:58 - 21:50", "1시간52분 (경유)", isDirect = false),
            TrainItemUi("KTX", "20:13 - 22:00", "1시간47분 (직통)", isDirect = true),
            TrainItemUi("ITX", "20:18 - 23:47", "3시간29분 (직통)", isDirect = true),
            TrainItemUi("KTX", "20:28 - 22:12", "1시간44분 (직통)", isDirect = true)
        )
    }

    fun loadRecommendedTrains() {
        _isAiRecommended.value = true
        _allTrains.value = _allTrains.value.mapIndexed { index, train ->
            if (index == 0) train.copy(isRecommended = true)
            else train
        }
    }

    fun clearRecommendedTrains() {
        _isAiRecommended.value = false
        _allTrains.value = _allTrains.value.map { it.copy(isRecommended = false) }
    }

    fun setFilter(filter: TrainFilter) {
        _filter.value = filter
    }

    val currentFilter: StateFlow<TrainFilter> = _filter
}