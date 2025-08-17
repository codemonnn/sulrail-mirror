package com.codemon.sulrail.presentation.ui.screen.train

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.MethodSelectScreen
import com.codemon.sulrail.presentation.ui.component.SelectionType

@Composable
fun TrainAddMethodSelectScreen(
    scheduleId: Long,
    onAiRecommendationClick: (Long) -> Unit = {},
    onManualAddClick: (Long) -> Unit = {}
) {
    MethodSelectScreen(
        type = SelectionType.TRAIN,
        scheduleId = scheduleId,
        onRecommendationClick = onAiRecommendationClick,
        onManualClick = onManualAddClick
    )
}

@Preview(showBackground = true)
@Composable
fun TrainAddMethodSelectScreenPreview() {
    SulrailTheme {
        TrainAddMethodSelectScreen(scheduleId = 1L)
    }
}
