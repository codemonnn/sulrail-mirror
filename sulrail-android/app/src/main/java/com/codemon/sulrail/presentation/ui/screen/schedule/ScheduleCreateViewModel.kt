package com.codemon.sulrail.presentation.ui.screen.schedule

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codemon.sulrail.domain.entity.Region
import com.codemon.sulrail.domain.entity.schedule.ScheduleCreate
import com.codemon.sulrail.domain.usecase.schedule.CreateScheduleUseCase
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
    private val createScheduleUseCase: CreateScheduleUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleCreateUiState())
    val uiState: StateFlow<ScheduleCreateUiState> = _uiState.asStateFlow()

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

    fun toggleThemeSelection(theme: TravelTheme) {
        _uiState.update { currentState ->
            val updatedThemes = if (currentState.selectedThemes.contains(theme)) {
                currentState.selectedThemes - theme
            } else {
                currentState.selectedThemes + theme
            }
            currentState.copy(selectedThemes = updatedThemes)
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
            executeScheduleCreation(currentState)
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

    private fun handleScheduleCreationResult(result: Result<Long>) {
        result.fold(
            onSuccess = { scheduleId ->
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        isScheduleCreated = true,
                        createdScheduleId = scheduleId
                    ) 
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
        _uiState.update { it.copy(isScheduleCreated = false) }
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
                state.selectedThemes.isNotEmpty()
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

    // 임시 더미 데이터 - 향후 Repository에서 가져올 예정
    fun getAvailableRegions(): List<Region> {
        return listOf(
            // 서울특별시
            Region(1L, "서울특별시", "강남구", "", "11680"),
            Region(2L, "서울특별시", "강동구", "", "11740"),
            Region(3L, "서울특별시", "강북구", "", "11305"),
            Region(4L, "서울특별시", "강서구", "", "11500"),
            Region(5L, "서울특별시", "관악구", "", "11620"),
            Region(6L, "서울특별시", "광진구", "", "11215"),
            Region(7L, "서울특별시", "구로구", "", "11530"),
            Region(8L, "서울특별시", "금천구", "", "11545"),
            Region(9L, "서울특별시", "노원구", "", "11350"),
            Region(10L, "서울특별시", "도봉구", "", "11320"),
            Region(11L, "서울특별시", "동대문구", "", "11230"),
            Region(12L, "서울특별시", "동작구", "", "11200"),
            Region(13L, "서울특별시", "마포구", "", "11440"),
            Region(14L, "서울특별시", "서대문구", "", "11410"),
            Region(15L, "서울특별시", "서초구", "", "11650"),
            Region(16L, "서울특별시", "성동구", "", "11200"),
            Region(17L, "서울특별시", "성북구", "", "11290"),
            Region(18L, "서울특별시", "송파구", "", "11710"),
            Region(19L, "서울특별시", "양천구", "", "11470"),
            Region(20L, "서울특별시", "영등포구", "", "11560"),
            Region(21L, "서울특별시", "용산구", "", "11170"),
            Region(22L, "서울특별시", "은평구", "", "11380"),
            Region(23L, "서울특별시", "종로구", "", "11110"),
            Region(24L, "서울특별시", "중구", "", "11140"),
            Region(25L, "서울특별시", "중랑구", "", "11260"),

            // 부산광역시
            Region(26L, "부산광역시", "강서구", "", "26440"),
            Region(27L, "부산광역시", "금정구", "", "26410"),
            Region(28L, "부산광역시", "남구", "", "26290"),
            Region(29L, "부산광역시", "동구", "", "26170"),
            Region(30L, "부산광역시", "동래구", "", "26260"),
            Region(31L, "부산광역시", "부산진구", "", "26230"),
            Region(32L, "부산광역시", "북구", "", "26320"),
            Region(33L, "부산광역시", "사상구", "", "26530"),
            Region(34L, "부산광역시", "사하구", "", "26380"),
            Region(35L, "부산광역시", "서구", "", "26140"),
            Region(36L, "부산광역시", "수영구", "", "26500"),
            Region(37L, "부산광역시", "연제구", "", "26470"),
            Region(38L, "부산광역시", "영도구", "", "26200"),
            Region(39L, "부산광역시", "중구", "", "26110"),
            Region(40L, "부산광역시", "해운대구", "", "26350"),
            Region(41L, "부산광역시", "기장군", "", "26710"),

            // 대구광역시
            Region(42L, "대구광역시", "남구", "", "27200"),
            Region(43L, "대구광역시", "달서구", "", "27290"),
            Region(44L, "대구광역시", "달성군", "", "27710"),
            Region(45L, "대구광역시", "동구", "", "27140"),
            Region(46L, "대구광역시", "북구", "", "27230"),
            Region(47L, "대구광역시", "서구", "", "27170"),
            Region(48L, "대구광역시", "수성구", "", "27260"),
            Region(49L, "대구광역시", "중구", "", "27110"),

            // 인천광역시
            Region(50L, "인천광역시", "계양구", "", "28245"),
            Region(51L, "인천광역시", "남동구", "", "28200"),
            Region(52L, "인천광역시", "동구", "", "28140"),
            Region(53L, "인천광역시", "미추홀구", "", "28177"),
            Region(54L, "인천광역시", "부평구", "", "28237"),
            Region(55L, "인천광역시", "서구", "", "28260"),
            Region(56L, "인천광역시", "연수구", "", "28185"),
            Region(57L, "인천광역시", "중구", "", "28110"),
            Region(58L, "인천광역시", "강화군", "", "28710"),
            Region(59L, "인천광역시", "옹진군", "", "28720"),

            // 광주광역시
            Region(60L, "광주광역시", "광산구", "", "29200"),
            Region(61L, "광주광역시", "남구", "", "29155"),
            Region(62L, "광주광역시", "동구", "", "29110"),
            Region(63L, "광주광역시", "북구", "", "29170"),
            Region(64L, "광주광역시", "서구", "", "29140"),

            // 대전광역시
            Region(65L, "대전광역시", "대덕구", "", "30230"),
            Region(66L, "대전광역시", "동구", "", "30110"),
            Region(67L, "대전광역시", "서구", "", "30140"),
            Region(68L, "대전광역시", "유성구", "", "30200"),
            Region(69L, "대전광역시", "중구", "", "30170"),

            // 울산광역시  
            Region(70L, "울산광역시", "남구", "", "31140"),
            Region(71L, "울산광역시", "동구", "", "31170"),
            Region(72L, "울산광역시", "북구", "", "31200"),
            Region(73L, "울산광역시", "중구", "", "31110"),
            Region(74L, "울산광역시", "울주군", "", "31710"),

            // 세종특별자치시
            Region(75L, "세종특별자치시", "", "", "36110"),

            // 경기도 주요 시/군
            Region(76L, "경기도", "수원시", "", "41111"),
            Region(77L, "경기도", "성남시", "", "41131"),
            Region(78L, "경기도", "고양시", "", "41287"),
            Region(79L, "경기도", "용인시", "", "41463"),
            Region(80L, "경기도", "부천시", "", "41195"),
            Region(81L, "경기도", "안산시", "", "41271"),
            Region(82L, "경기도", "안양시", "", "41171"),
            Region(83L, "경기도", "남양주시", "", "41360"),
            Region(84L, "경기도", "화성시", "", "41590"),
            Region(85L, "경기도", "평택시", "", "41220"),
            Region(86L, "경기도", "의정부시", "", "41150"),
            Region(87L, "경기도", "시흥시", "", "41390"),
            Region(88L, "경기도", "파주시", "", "41480"),
            Region(89L, "경기도", "광명시", "", "41210"),
            Region(90L, "경기도", "김포시", "", "41570"),
            Region(91L, "경기도", "군포시", "", "41410"),
            Region(92L, "경기도", "광주시", "", "41610"),
            Region(93L, "경기도", "이천시", "", "41500"),
            Region(94L, "경기도", "양주시", "", "41630"),
            Region(95L, "경기도", "오산시", "", "41370"),
            Region(96L, "경기도", "구리시", "", "41310"),
            Region(97L, "경기도", "안성시", "", "41550"),
            Region(98L, "경기도", "포천시", "", "41650"),
            Region(99L, "경기도", "의왕시", "", "41430"),
            Region(100L, "경기도", "하남시", "", "41450"),
            Region(101L, "경기도", "여주시", "", "41670"),
            Region(102L, "경기도", "양평군", "", "41820"),
            Region(103L, "경기도", "동두천시", "", "41250"),
            Region(104L, "경기도", "과천시", "", "41290"),
            Region(105L, "경기도", "가평군", "", "41800"),
            Region(106L, "경기도", "연천군", "", "41825"),

            // 강원특별자치도
            Region(107L, "강원특별자치도", "춘천시", "", "51110"),
            Region(108L, "강원특별자치도", "원주시", "", "51130"),
            Region(109L, "강원특별자치도", "강릉시", "", "51150"),
            Region(110L, "강원특별자치도", "동해시", "", "51170"),
            Region(111L, "강원특별자치도", "태백시", "", "51190"),
            Region(112L, "강원특별자치도", "속초시", "", "51210"),
            Region(113L, "강원특별자치도", "삼척시", "", "51230"),
            Region(114L, "강원특별자치도", "홍천군", "", "51720"),
            Region(115L, "강원특별자치도", "횡성군", "", "51730"),
            Region(116L, "강원특별자치도", "영월군", "", "51750"),
            Region(117L, "강원특별자치도", "평창군", "", "51760"),
            Region(118L, "강원특별자치도", "정선군", "", "51770"),
            Region(119L, "강원특별자치도", "철원군", "", "51780"),
            Region(120L, "강원특별자치도", "화천군", "", "51790"),
            Region(121L, "강원특별자치도", "양구군", "", "51800"),
            Region(122L, "강원특별자치도", "인제군", "", "51810"),
            Region(123L, "강원특별자치도", "고성군", "", "51820"),
            Region(124L, "강원특별자치도", "양양군", "", "51830"),

            // 충청북도
            Region(125L, "충청북도", "청주시", "", "43111"),
            Region(126L, "충청북도", "충주시", "", "43130"),
            Region(127L, "충청북도", "제천시", "", "43150"),
            Region(128L, "충청북도", "보은군", "", "43720"),
            Region(129L, "충청북도", "옥천군", "", "43730"),
            Region(130L, "충청북도", "영동군", "", "43740"),
            Region(131L, "충청북도", "증평군", "", "43745"),
            Region(132L, "충청북도", "진천군", "", "43750"),
            Region(133L, "충청북도", "괴산군", "", "43760"),
            Region(134L, "충청북도", "음성군", "", "43770"),
            Region(135L, "충청북도", "단양군", "", "43800"),

            // 충청남도
            Region(136L, "충청남도", "천안시", "", "44131"),
            Region(137L, "충청남도", "공주시", "", "44150"),
            Region(138L, "충청남도", "보령시", "", "44180"),
            Region(139L, "충청남도", "아산시", "", "44200"),
            Region(140L, "충청남도", "서산시", "", "44210"),
            Region(141L, "충청남도", "논산시", "", "44230"),
            Region(142L, "충청남도", "계룡시", "", "44250"),
            Region(143L, "충청남도", "당진시", "", "44270"),
            Region(144L, "충청남도", "금산군", "", "44710"),
            Region(145L, "충청남도", "부여군", "", "44760"),
            Region(146L, "충청남도", "서천군", "", "44770"),
            Region(147L, "충청남도", "청양군", "", "44790"),
            Region(148L, "충청남도", "홍성군", "", "44800"),
            Region(149L, "충청남도", "예산군", "", "44810"),
            Region(150L, "충청남도", "태안군", "", "44825"),

            // 전북특별자치도
            Region(151L, "전북특별자치도", "전주시", "", "45111"),
            Region(152L, "전북특별자치도", "군산시", "", "45130"),
            Region(153L, "전북특별자치도", "익산시", "", "45140"),
            Region(154L, "전북특별자치도", "정읍시", "", "45180"),
            Region(155L, "전북특별자치도", "남원시", "", "45190"),
            Region(156L, "전북특별자치도", "김제시", "", "45210"),
            Region(157L, "전북특별자치도", "완주군", "", "45710"),
            Region(158L, "전북특별자치도", "진안군", "", "45720"),
            Region(159L, "전북특별자치도", "무주군", "", "45730"),
            Region(160L, "전북특별자치도", "장수군", "", "45740"),
            Region(161L, "전북특별자치도", "임실군", "", "45750"),
            Region(162L, "전북특별자치도", "순창군", "", "45790"),
            Region(163L, "전북특별자치도", "고창군", "", "45790"),
            Region(164L, "전북특별자치도", "부안군", "", "45800"),

            // 전라남도
            Region(165L, "전라남도", "목포시", "", "46110"),
            Region(166L, "전라남도", "여수시", "", "46130"),
            Region(167L, "전라남도", "순천시", "", "46150"),
            Region(168L, "전라남도", "나주시", "", "46170"),
            Region(169L, "전라남도", "광양시", "", "46230"),
            Region(170L, "전라남도", "담양군", "", "46710"),
            Region(171L, "전라남도", "곡성군", "", "46720"),
            Region(172L, "전라남도", "구례군", "", "46730"),
            Region(173L, "전라남도", "고흥군", "", "46770"),
            Region(174L, "전라남도", "보성군", "", "46780"),
            Region(175L, "전라남도", "화순군", "", "46790"),
            Region(176L, "전라남도", "장흥군", "", "46800"),
            Region(177L, "전라남도", "강진군", "", "46810"),
            Region(178L, "전라남도", "해남군", "", "46820"),
            Region(179L, "전라남도", "영암군", "", "46830"),
            Region(180L, "전라남도", "무안군", "", "46840"),
            Region(181L, "전라남도", "함평군", "", "46860"),
            Region(182L, "전라남도", "영광군", "", "46870"),
            Region(183L, "전라남도", "장성군", "", "46880"),
            Region(184L, "전라남도", "완도군", "", "46890"),
            Region(185L, "전라남도", "진도군", "", "46900"),
            Region(186L, "전라남도", "신안군", "", "46910"),

            // 경상북도
            Region(187L, "경상북도", "포항시", "", "47111"),
            Region(188L, "경상북도", "경주시", "", "47130"),
            Region(189L, "경상북도", "김천시", "", "47150"),
            Region(190L, "경상북도", "안동시", "", "47170"),
            Region(191L, "경상북도", "구미시", "", "47190"),
            Region(192L, "경상북도", "영주시", "", "47210"),
            Region(193L, "경상북도", "영천시", "", "47230"),
            Region(194L, "경상북도", "상주시", "", "47250"),
            Region(195L, "경상북도", "문경시", "", "47280"),
            Region(196L, "경상북도", "경산시", "", "47290"),
            Region(197L, "경상북도", "의성군", "", "47730"),
            Region(198L, "경상북도", "청송군", "", "47750"),
            Region(199L, "경상북도", "영양군", "", "47760"),
            Region(200L, "경상북도", "영덕군", "", "47770"),
            Region(201L, "경상북도", "청도군", "", "47820"),
            Region(202L, "경상북도", "고령군", "", "47830"),
            Region(203L, "경상북도", "성주군", "", "47840"),
            Region(204L, "경상북도", "칠곡군", "", "47850"),
            Region(205L, "경상북도", "예천군", "", "47900"),
            Region(206L, "경상북도", "봉화군", "", "47920"),
            Region(207L, "경상북도", "울진군", "", "47930"),
            Region(208L, "경상북도", "울릉군", "", "47940"),

            // 경상남도
            Region(209L, "경상남도", "창원시", "", "48121"),
            Region(210L, "경상남도", "진주시", "", "48170"),
            Region(211L, "경상남도", "통영시", "", "48220"),
            Region(212L, "경상남도", "사천시", "", "48240"),
            Region(213L, "경상남도", "김해시", "", "48250"),
            Region(214L, "경상남도", "밀양시", "", "48270"),
            Region(215L, "경상남도", "거제시", "", "48330"),
            Region(216L, "경상남도", "양산시", "", "48360"),
            Region(217L, "경상남도", "의령군", "", "48720"),
            Region(218L, "경상남도", "함안군", "", "48730"),
            Region(219L, "경상남도", "창녕군", "", "48740"),
            Region(220L, "경상남도", "고성군", "", "48820"),
            Region(221L, "경상남도", "남해군", "", "48840"),
            Region(222L, "경상남도", "하동군", "", "48850"),
            Region(223L, "경상남도", "산청군", "", "48860"),
            Region(224L, "경상남도", "함양군", "", "48870"),
            Region(225L, "경상남도", "거창군", "", "48880"),
            Region(226L, "경상남도", "합천군", "", "48890"),

            // 제주특별자치도
            Region(227L, "제주특별자치도", "제주시", "", "50110"),
            Region(228L, "제주특별자치도", "서귀포시", "", "50130")
        )
    }
}