package com.codemon.sulrail.presentation.ui.screen.place

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.MethodSelectScreen
import com.codemon.sulrail.presentation.ui.component.SelectionType

@Composable
fun PlaceAddMethodSelectScreen(
    scheduleId: Long,
    onAiRecommendationClick: (Long) -> Unit = {},
    onManualAddClick: (Long) -> Unit = {}
) {
    MethodSelectScreen(
        type = SelectionType.PLACE,
        scheduleId = scheduleId,
        onRecommendationClick = onAiRecommendationClick,
        onManualClick = onManualAddClick
    )
}

@Preview(showBackground = true)
@Composable
fun PlaceAddMethodSelectScreenPreview() {
    SulrailTheme {
        PlaceAddMethodSelectScreen(scheduleId = 1L)
    }
}