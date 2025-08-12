package com.codemon.sulrail.presentation.ui.component.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 티켓과 좌석 정보를 표시하는 공통 컴포넌트
 * 스케줄 상세 화면이나 예약 관련 화면에서 재사용 가능
 */
@Composable
fun TicketInfo(
    ticketCount: Int,
    seatCount: Int,
    modifier: Modifier = Modifier,
    iconColor: Color = MaterialTheme.colorScheme.onSurface,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    ticketType: String = "KTX",
    seatType: String = "지정좌석"
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 티켓 아이콘과 개수
        TicketItem(
            icon = Icons.Default.ConfirmationNumber,
            iconDescription = "티켓",
            type = ticketType,
            count = ticketCount,
            iconColor = iconColor,
            textColor = textColor
        )

        // 좌석 아이콘과 개수
        TicketItem(
            icon = Icons.Default.EventSeat,
            iconDescription = "좌석",
            type = seatType,
            count = seatCount,
            iconColor = iconColor,
            textColor = textColor
        )
    }
}

@Composable
private fun TicketItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconDescription: String,
    type: String,
    count: Int,
    iconColor: Color,
    textColor: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconDescription,
            tint = iconColor,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = type,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor
        )
        Text(
            text = "x$count",
            style = MaterialTheme.typography.bodySmall,
            color = textColor
        )
    }
}