package com.codemon.sulrail.presentation.ui.screen.place

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.MethodSelectScreen
import com.codemon.sulrail.presentation.ui.component.SelectionType

@Composable
fun PlaceMethodSelectScreen(
    scheduleId: Long,
    onRecommendationClick: (Long) -> Unit = {},
    onManualAddClick: (Long) -> Unit = {}
) {
    MethodSelectScreen(
        type = SelectionType.PLACE,
        scheduleId = scheduleId,
        onRecommendationClick = onRecommendationClick,
        onManualClick = onManualAddClick
    )
}

@Preview(showBackground = true)
@Composable
fun PlaceMethodSelectScreenPreview() {
    SulrailTheme {
        PlaceMethodSelectScreen(scheduleId = 1L)
    }
}