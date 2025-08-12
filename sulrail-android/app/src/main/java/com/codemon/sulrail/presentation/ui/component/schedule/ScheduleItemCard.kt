package com.codemon.sulrail.presentation.ui.component.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailItem
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleItemType
import com.codemon.sulrail.presentation.ui.screen.schedule.TrainInfo

/**
 * 스케줄 상세 화면에서 사용되는 개별 일정 아이템 카드
 * 장소, 기차, 커스텀 플랜 등 다양한 타입의 아이템을 표시
 * 드래그 앤 드롭, 편집 모드, 일정 조정 모드 등 다양한 상호작용 지원
 * 
 * @param item 표시할 스케줄 아이템 데이터
 * @param index 리스트에서의 인덱스 (드래그 앤 드롭용)
 * @param isSelected 현재 선택된 아이템인지 여부 (지도 마커 연동)
 * @param isLast 리스트의 마지막 아이템인지 여부 (연결선 표시용)
 * @param isEditMode 편집 모드 활성화 여부
 * @param isSelectedForEdit 편집 모드에서 선택된 아이템인지 여부
 * @param isDraggedItem 현재 드래그 중인 아이템인지 여부
 * @param dragOffset 드래그 오프셋 (드래그 중일 때 위치 조정)
 * @param isScheduleAdjustMode 일정 조정 모드 활성화 여부
 * @param selectedItemForAdjust 일정 조정 모드에서 선택된 아이템 ID
 * @param onClick 아이템 클릭 콜백 (Bottom Sheet 표시용)
 * @param onToggleCompletion 완료 상태 토글 콜백
 * @param onToggleEditSelection 편집 모드에서 선택 토글 콜백
 * @param onDragStart 드래그 시작 콜백 (인덱스 전달)
 * @param onDragEnd 드래그 종료 콜백 (시작 인덱스, 종료 인덱스)
 * @param onDrag 드래그 중 콜백 (오프셋 변화)
 */
@Composable
fun ScheduleDetailItemCard(
    item: ScheduleDetailItem,
    index: Int,
    isSelected: Boolean,
    isLast: Boolean,
    isEditMode: Boolean = false,
    isSelectedForEdit: Boolean = false,
    isDraggedItem: Boolean = false,
    dragOffset: Offset = Offset.Zero,
    isScheduleAdjustMode: Boolean = false,
    selectedItemForAdjust: String? = null,
    onClick: () -> Unit,
    onToggleCompletion: () -> Unit,
    onToggleEditSelection: () -> Unit = {},
    onDragStart: (Int) -> Unit = {},
    onDragEnd: (Int, Int) -> Unit = { _, _ -> },
    onDrag: (Offset) -> Unit = {}
) {
    Column {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onClick() }
                .let { modifier ->
                    if (isDraggedItem) {
                        modifier
                            .graphicsLayer {
                                translationY = dragOffset.y
                                alpha = 0.8f
                                scaleX = 1.05f
                                scaleY = 1.05f
                            }
                            .zIndex(1f)
                    } else {
                        modifier
                    }
                },
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) {
                    primaryLight.copy(alpha = 0.1f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            border = if (isSelected) {
                androidx.compose.foundation.BorderStroke(2.dp, primaryLight)
            } else null,
            elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp)
        ) {
            Surface {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 편집 모드/일정 조정 모드에 따른 아이콘 표시
                    when {
                        isEditMode && !isScheduleAdjustMode -> {
                            // 편집 모드: 체크박스
                            Checkbox(
                                checked = isSelectedForEdit,
                                onCheckedChange = { onToggleEditSelection() },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = primaryLight
                                )
                            )
                        }

                        isScheduleAdjustMode -> {
                            // 일정 조정 모드: 라디오 버튼
                            RadioButton(
                                selected = selectedItemForAdjust == item.id,
                                onClick = { onClick() },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = primaryLight
                                )
                            )
                        }

                        else -> {
                            // 일반 모드: 순서 번호/아이콘
                            ScheduleItemIcon(
                                item = item,
                                index = index,
                                isSelected = isSelected,
                                isCompleted = item.isCompleted
                            )
                        }
                    }

                    // 일정 정보
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) primaryLight else MaterialTheme.colorScheme.onSurface
                        )

                        item.subtitle?.let { subtitle ->
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // 주소 정보 (별도 줄에 표시)
                        item.address?.let { address ->
                            if (address.isNotEmpty()) {
                                Text(
                                    text = address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }

                        // 기차 정보
                        item.trainInfo?.let { trainInfo ->
                            TrainInfoChip(trainInfo = trainInfo)
                        }

                        // 시간과 거리 정보
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            item.time?.let { time ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = time,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            item.distance?.let { distance ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsWalk,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = distance,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // 편집 모드에서만 드래그 핸들 표시 (일정 조정 모드에서는 드래그 불가)
                    if (isEditMode && !isScheduleAdjustMode) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = {
                                            onDragStart(index)
                                        },
                                        onDragEnd = {
                                            onDragEnd(index, index)
                                        },
                                        onDrag = { change, dragAmount ->
                                            onDrag(dragAmount)
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "순서 변경",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 연결선 (마지막 아이템이 아닌 경우)
        if (!isLast) {
            Box(
                modifier = Modifier
                    .padding(start = 28.dp)
                    .width(2.dp)
                    .height(16.dp)
                    .background(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
            )
        }
    }
}

/**
 * 스케줄 아이템 타입에 따른 아이콘을 표시하는 컴포넌트
 * 원형 배경에 아이템 타입별 아이콘과 인덱스 번호를 표시
 * 선택 상태와 완료 상태에 따라 색상과 스타일이 변경됨
 * 
 * @param item 아이콘을 표시할 스케줄 아이템
 * @param index 아이템의 순서 번호 (1부터 시작)
 * @param isSelected 현재 선택된 아이템인지 여부
 * @param isCompleted 완료된 아이템인지 여부
 */
@Composable
private fun ScheduleItemIcon(
    item: ScheduleDetailItem,
    index: Int,
    isSelected: Boolean,
    isCompleted: Boolean
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .background(
                color = when {
                    isCompleted -> Color(0xFF4CAF50)
                    isSelected -> when (item.type) {
                        ScheduleItemType.ATTRACTION -> primaryLight.copy(alpha = 0.9f)
                        ScheduleItemType.RESTAURANT -> Color(0xFFFF8A8A)
                        ScheduleItemType.TRAIN -> Color(0xFF6EDDD6)
                        ScheduleItemType.ACCOMMODATION -> Color(0xFFAB7EC8)
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    }

                    else -> when (item.type) {
                        ScheduleItemType.ATTRACTION -> primaryLight
                        ScheduleItemType.RESTAURANT -> Color(0xFFFF6B6B)
                        ScheduleItemType.TRAIN -> Color(0xFF4ECDC4)
                        ScheduleItemType.ACCOMMODATION -> Color(0xFF9B59B6)
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    }
                },
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            isCompleted -> {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "완료",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            item.type == ScheduleItemType.TRAIN -> {
                Text(
                    text = "🚄",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            item.type == ScheduleItemType.ACCOMMODATION -> {
                Text(
                    text = "🏨",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            else -> {
                Text(
                    text = (index + 1).toString(),
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * 기차 정보를 칩 형태로 표시하는 컴포넌트
 * 기차 번호, 출발/도착 시간, 소요 시간을 컴팩트하게 표시
 * 
 * @param trainInfo 표시할 기차 정보 (번호, 시간, 소요시간 등)
 */
@Composable
private fun TrainInfoChip(trainInfo: TrainInfo) {
    Surface(
        modifier = Modifier.padding(top = 4.dp),
        color = Color(0xFF4ECDC4).copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = trainInfo.trainType,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4ECDC4)
                )
                trainInfo.trainNumber?.let { number ->
                    Text(
                        text = number,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF4ECDC4)
                    )
                }
            }
            Text(
                text = "${trainInfo.departureTime} → ${trainInfo.arrivalTime} ${trainInfo.duration} (${trainInfo.seatType ?: "직통"})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}