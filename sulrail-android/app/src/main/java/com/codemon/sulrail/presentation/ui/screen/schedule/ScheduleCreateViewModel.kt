package com.codemon.sulrail.presentation.ui.screen.schedule

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.Region
import com.codemon.sulrail.domain.entity.schedule.ScheduleCreate
import com.codemon.sulrail.domain.entity.schedule.ScheduleAiCreate
import com.codemon.sulrail.domain.usecase.schedule.CreateScheduleUseCase
import com.codemon.sulrail.domain.usecase.schedule.CreateAiScheduleUseCase
import com.codemon.sulrail.domain.usecase.region.GetRegionsUseCase
import com.codemon.sulrail.presentation.model.CompanionType
import com.codemon.sulrail.presentation.model.ScheduleCreateUiState
import com.codemon.sulrail.presentation.model.TravelStyle
import com.codemon.sulrail.presentation.model.TravelTheme
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

private const val TAG = "ScheduleCreateViewModel"
@HiltViewModel
class ScheduleCreateViewModel @Inject constructor(
    private val createScheduleUseCase: CreateScheduleUseCase,
    private val createAiScheduleUseCase: CreateAiScheduleUseCase,
    private val getRegionsUseCase: GetRegionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleCreateUiState())
    val uiState: StateFlow<ScheduleCreateUiState> = _uiState.asStateFlow()

    init {
        loadRegions()
    }

    fun setAiRecommendationMode(isAiMode: Boolean) {
        _uiState.update { currentState ->
            val newState = currentState.copy(isAiRecommendationMode = isAiMode)
            newState.copy(isCreateButtonEnabled = validateForm(newState))
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { currentState ->
            currentState.copy(
                title = title,
                isCreateButtonEnabled = validateForm(currentState.copy(title = title))
            )
        }
    }

    fun updateStartDate(date: LocalDate) {
        val today = LocalDate.now()

        Log.d(TAG, "updateStartDate: updateStartDate 호출됨: $date")
        
        _uiState.update { currentState ->
            // 오늘 이전 날짜 선택 시 검증 실패
            if (date.isBefore(today)) {
                Log.d(TAG, "updateStartDate: 출발일 검증 실패: $date < $today")
                currentState.copy(
                    errorMessage = "출발일은 오늘(${today}) 이후 날짜만 선택할 수 있습니다. 선택한 날짜: ${date}",
                    isStartDatePickerVisible = false
                )
            } else {
                // 유효한 날짜인 경우에만 업데이트
                Log.d(TAG, "updateStartDate: 출발일 업데이트 성공: $date")
                val updatedState = currentState.copy(
                    startDate = date,
                    endDate = adjustEndDateIfInvalid(currentState.endDate, date),
                    isStartDatePickerVisible = false,
                    errorMessage = null
                )
                Log.d(TAG, "updateStartDate: 새로운 출발일: ${updatedState.startDate}")
                updatedState.copy(isCreateButtonEnabled = validateForm(updatedState))
            }
        }
    }

    fun updateEndDate(date: LocalDate) {
        Log.d(TAG, "updateEndDate: updateEndDate 호출됨: $date")
        _uiState.update { currentState ->
            val validEndDate = validateEndDate(date, currentState.startDate)
            if (validEndDate == null && currentState.startDate != null) {
                // 출발일보다 이른 도착일 선택 시 에러 메시지 표시
                Log.d(TAG, "updateEndDate: 도착일 검증 실패: $date < ${currentState.startDate}")
                currentState.copy(
                    errorMessage = "도착일은 출발일 이후 날짜여야 합니다.",
                    isEndDatePickerVisible = false
                )
            } else {
                Log.d(TAG, "updateEndDate: 도착일 업데이트 성공: $validEndDate")
                val updatedState = currentState.copy(
                    endDate = validEndDate,
                    isEndDatePickerVisible = false,
                    errorMessage = null
                )
                Log.d(TAG, "updateEndDate: 새로운 도착일: ${updatedState.endDate}")
                updatedState.copy(isCreateButtonEnabled = validateForm(updatedState))
            }
        }
    }

    private fun adjustEndDateIfInvalid(endDate: LocalDate?, startDate: LocalDate): LocalDate? {
        return if (endDate != null && startDate > endDate) null else endDate
    }

    private fun validateEndDate(endDate: LocalDate, startDate: LocalDate?): LocalDate? {
        return if (startDate != null && endDate < startDate) null else endDate
    }

    fun toggleRegionSelection(region: Region) {
        _uiState.update { currentState ->
            val updatedRegions = if (currentState.selectedRegions.contains(region)) {
                currentState.selectedRegions - region
            } else {
                currentState.selectedRegions + region
            }
            val newState = currentState.copy(selectedRegions = updatedRegions)
            newState.copy(isCreateButtonEnabled = validateForm(newState))
        }
    }

    fun selectTheme(theme: TravelTheme) {
        _uiState.update { currentState ->
            currentState.copy(selectedTheme = theme)
        }
    }

    fun updateCompanionType(companionType: CompanionType) {
        _uiState.update { currentState ->
            currentState.copy(selectedCompanionType = companionType)
        }
    }

    fun updateTravelStyle(travelStyle: TravelStyle) {
        _uiState.update { currentState ->
            currentState.copy(selectedTravelStyle = travelStyle)
        }
    }

    fun updateDepartureRegion(region: Region) {
        _uiState.update { currentState ->
            val newState = currentState.copy(departureRegion = region)
            newState.copy(isCreateButtonEnabled = validateForm(newState))
        }
    }

    fun updateArrivalRegion(region: Region) {
        _uiState.update { currentState ->
            val newState = currentState.copy(arrivalRegion = region)
            newState.copy(isCreateButtonEnabled = validateForm(newState))
        }
    }

    fun showStartDatePicker() {
        _uiState.update { it.copy(isStartDatePickerVisible = true) }
    }

    fun hideStartDatePicker() {
        _uiState.update { it.copy(isStartDatePickerVisible = false) }
    }

    fun showEndDatePicker() {
        _uiState.update { it.copy(isEndDatePickerVisible = true) }
    }

    fun hideEndDatePicker() {
        _uiState.update { it.copy(isEndDatePickerVisible = false) }
    }

    fun createSchedule() {
        val currentState = _uiState.value
        
        val validationResult = getValidationError(currentState)
        if (validationResult != null) {
            _uiState.update { it.copy(errorMessage = validationResult) }
            return
        }

        viewModelScope.launch {
            if (currentState.isAiRecommendationMode) {
                executeAiScheduleCreation(currentState)
            } else {
                executeScheduleCreation(currentState)
            }
        }
    }

    private fun getValidationError(state: ScheduleCreateUiState): String? {
        return when {
            !validateForm(state) -> "필수 항목을 모두 입력해주세요."
            state.startDate == null || state.endDate == null -> "여행 날짜를 선택해주세요."
            else -> null
        }
    }

    private suspend fun executeScheduleCreation(state: ScheduleCreateUiState) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        try {
            val result = createScheduleUseCase(
                ScheduleCreate(
                    title = state.title,
                    startDate = state.startDate.toString(),
                    endDate = state.endDate.toString()
                )
            )

            handleScheduleCreationResult(result)

        } catch (e: Exception) {
            handleScheduleCreationError(e)
        }
    }

    private suspend fun executeAiScheduleCreation(state: ScheduleCreateUiState) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        try {
            // 출발지, 여행지들, 도착지 순서로 regionCodes 구성
            val regionCodes = mutableListOf<String>().apply {
                // 1. 출발지 추가
                state.departureRegion?.let { add(it.code) }
                
                // 2. 여행지들 추가
                addAll(state.selectedRegions.map { it.code })
                
                // 3. 도착지 추가 (출발지와 다른 경우에만)
                state.arrivalRegion?.let { arrivalRegion ->
//                    if (arrivalRegion.code != state.departureRegion?.code) {
                    add(arrivalRegion.code)
//                    }
                }
            }
            
            Log.d(TAG, "AI 일정 생성 요청 데이터:")
            Log.d(TAG, "- 출발지: ${state.departureRegion?.let { "${it.sdName} ${it.sggName} (${it.code})" }}")
            Log.d(TAG, "- 여행지: ${state.selectedRegions.map { "${it.sdName} ${it.sggName} (${it.code})" }}")
            Log.d(TAG, "- 도착지: ${state.arrivalRegion?.let { "${it.sdName} ${it.sggName} (${it.code})" }}")
            Log.d(TAG, "- 최종 regionCodes: $regionCodes")
            
            val result = createAiScheduleUseCase(
                ScheduleAiCreate(
                    title = state.title,
                    startDate = state.startDate!!,
                    endDate = state.endDate!!,
                    regionCodes = regionCodes,
                    selectedTheme = convertPresentationThemeToDomain(state.selectedTheme!!),
                    companionType = convertPresentationCompanionToDomain(state.selectedCompanionType),
                    scheduleStyle = convertPresentationStyleToDomain(state.selectedTravelStyle)
                )
            )

            handleScheduleCreationResult(result)

        } catch (e: Exception) {
            handleScheduleCreationError(e)
        }
    }

    private fun convertPresentationThemeToDomain(theme: TravelTheme): com.codemon.sulrail.domain.model.TravelTheme {
        return when (theme) {
            TravelTheme.CULTURE_HISTORY -> com.codemon.sulrail.domain.model.TravelTheme.CULTURE_HISTORY
            TravelTheme.NATURE_HEALING -> com.codemon.sulrail.domain.model.TravelTheme.NATURE_RELAX
            TravelTheme.ALCOHOL -> com.codemon.sulrail.domain.model.TravelTheme.WITH_ALCOHOL
            TravelTheme.PHOTO_SPOT -> com.codemon.sulrail.domain.model.TravelTheme.PHOTO_SPOT
            TravelTheme.FESTIVAL_ACTIVITY -> com.codemon.sulrail.domain.model.TravelTheme.ACTIVITY_EXPERIENCE
        }
    }

    private fun convertPresentationCompanionToDomain(companion: CompanionType): com.codemon.sulrail.domain.model.CompanionType {
        return when (companion) {
            CompanionType.ALONE -> com.codemon.sulrail.domain.model.CompanionType.SOLO
            CompanionType.FRIEND -> com.codemon.sulrail.domain.model.CompanionType.FRIEND
            CompanionType.FAMILY -> com.codemon.sulrail.domain.model.CompanionType.FAMILY
            CompanionType.COUPLE -> com.codemon.sulrail.domain.model.CompanionType.COUPLE
            CompanionType.CHILDREN -> com.codemon.sulrail.domain.model.CompanionType.FAMILY
        }
    }

    private fun convertPresentationStyleToDomain(style: TravelStyle): com.codemon.sulrail.domain.model.ScheduleStyle {
        return when (style) {
            TravelStyle.FAST -> com.codemon.sulrail.domain.model.ScheduleStyle.TIGHT
            TravelStyle.SLOW -> com.codemon.sulrail.domain.model.ScheduleStyle.RELAXED
        }
    }

    private fun handleScheduleCreationResult(result: Result<Any>) {
        result.fold(
            onSuccess = { data ->
                when (data) {
                    is String -> {
                        // AI 일정 생성 성공 - aiCreatedId 저장
                        _uiState.update { 
                            it.copy(
                                isLoading = false, 
                                isScheduleCreated = true,
                                createdAiScheduleId = data
                            ) 
                        }
                    }
                    is Long -> {
                        // 일반 일정 생성 성공 - ID만 저장
                        _uiState.update { 
                            it.copy(
                                isLoading = false, 
                                isScheduleCreated = true,
                                createdScheduleId = data
                            ) 
                        }
                    }
                }
            },
            onFailure = { error ->
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        errorMessage = "일정 생성에 실패했습니다: ${error.message}"
                    ) 
                }
            }
        )
    }

    private fun handleScheduleCreationError(error: Exception) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = "일정 생성에 실패했습니다. 다시 시도해주세요."
            )
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetScheduleCreatedFlag() {
        _uiState.update { it.copy(
            isScheduleCreated = false,
            isLoading = false
        ) }
    }

    private fun loadRegions() {
        viewModelScope.launch {
            try {
                getRegionsUseCase().fold(
                    onSuccess = { regions ->
                        _uiState.update { it.copy(regions = regions) }
                    },
                    onFailure = { error ->
                        // 지역 로드 실패 시 에러 처리 (선택적)
                        Log.e(TAG, "Failed to load regions", error)
                    }
                )
            } catch (e: Exception) {
                Log.e(TAG, "Exception loading regions", e)
            }
        }
    }

    private fun validateForm(state: ScheduleCreateUiState): Boolean {
        return if (state.isAiRecommendationMode) {
            validateAiModeForm(state)
        } else {
            validateDirectModeForm(state)
        }
    }

    private fun validateAiModeForm(state: ScheduleCreateUiState): Boolean {
        return validateBasicForm(state) &&
                state.departureRegion != null &&
                state.arrivalRegion != null &&
                state.selectedRegions.isNotEmpty() &&
                state.selectedTheme != null
    }

    private fun validateDirectModeForm(state: ScheduleCreateUiState): Boolean {
        return validateBasicForm(state)
    }

    private fun validateBasicForm(state: ScheduleCreateUiState): Boolean {
        return state.title.isNotBlank() &&
                state.startDate != null &&
                state.endDate != null &&
                state.isValidPeriod
    }

}