package com.codemon.sulrail.presentation.ui.screen.schedule

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.MethodSelectScreen
import com.codemon.sulrail.presentation.ui.component.SelectionType

@Composable
fun ScheduleMethodSelectScreen(
    onAiRecommendationClick: () -> Unit = {},
    onManualPlanningClick: () -> Unit = {}
) {
    MethodSelectScreen(
        type = SelectionType.SCHEDULE,
        scheduleId = 0L, // scheduleId는 일정 생성 시에는 사용하지 않음
        onRecommendationClick = { onAiRecommendationClick() },
        onManualClick = { onManualPlanningClick() }
    )
}

@Preview(showBackground = true)
@Composable
fun ScheduleMethodSelectScreenPreview() {
    SulrailTheme {
        ScheduleMethodSelectScreen()
    }
}