package com.codemon.sulrail.presentation.ui.component.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailUiState

@Composable
fun BottomActionButtons(
    modifier: Modifier = Modifier,
    uiState: ScheduleDetailUiState,
    onAddPlaceClick: () -> Unit,
    onAddTrainClick: () -> Unit,
    onEditClick: () -> Unit,
    onSelectClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditCompleteClick: () -> Unit,
    onToggleItemSelection: (Long) -> Unit,
    onRecreateClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        when {
            uiState.isAiSelectionMode -> {
                // AI 추천 후 "선택", "재요청" 버튼 표시
                AiSelectionButtons(
                    onSelectClick = onSelectClick,
                    onRecreateClick = onRecreateClick,
                    isLoading = uiState.isLoading
                )
            }
            uiState.isEditMode -> {
                // 편집 모드: "삭제하기", "수정완료" 버튼
                EditModeButtons(
                    onDeleteClick = onDeleteClick,
                    onEditCompleteClick = onEditCompleteClick,
                    hasSelectedItems = uiState.selectedItemsForEdit.isNotEmpty()
                )
            }
            uiState.isFromScheduleMain -> {
                // ScheduleMain에서 온 경우: "장소 추가", "기차 추가", "편집" 버튼
                ScheduleMainModeButtons(
                    onAddPlaceClick = onAddPlaceClick,
                    onAddTrainClick = onAddTrainClick,
                    onEditClick = onEditClick
                )
            }
            else -> {
                // 일반 모드: "장소 추가", "기차 추가", "편집" 버튼
                NormalModeButtons(
                    onAddPlaceClick = onAddPlaceClick,
                    onAddTrainClick = onAddTrainClick,
                    onEditClick = onEditClick
                )
            }
        }
    }
}

@Composable
private fun AiSelectionButtons(
    onSelectClick: () -> Unit,
    onRecreateClick: () -> Unit,
    isLoading: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onSelectClick,
            enabled = !isLoading,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight,
                disabledContainerColor = primaryLight.copy(alpha = 0.3f)
            )
        ) {
            Text(
                text = "선택",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        Button(
            onClick = onRecreateClick,
            enabled = !isLoading,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                disabledContainerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)
            )
        ) {
            Text(
                text = "재요청",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EditModeButtons(
    onDeleteClick: () -> Unit,
    onEditCompleteClick: () -> Unit,
    hasSelectedItems: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onDeleteClick,
            enabled = hasSelectedItems,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                disabledContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.3f)
            )
        ) {
            Text(
                text = "삭제하기",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        Button(
            onClick = onEditCompleteClick,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight
            )
        ) {
            Text(
                text = "수정완료",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun NormalModeButtons(
    onAddPlaceClick: () -> Unit,
    onAddTrainClick: () -> Unit,
    onEditClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onAddPlaceClick,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight
            )
        ) {
            Text(
                text = "장소 추가",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        Button(
            onClick = onAddTrainClick,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight
            )
        ) {
            Text(
                text = "기차 추가",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        IconButton(
            onClick = onEditClick,
            modifier = Modifier
                .size(52.dp)
                .background(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "편집",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ScheduleMain에서 온 경우의 버튼들 (일정조정 버튼 제거)
@Composable
private fun ScheduleMainModeButtons(
    onAddPlaceClick: () -> Unit,
    onAddTrainClick: () -> Unit,
    onEditClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onAddPlaceClick,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight
            )
        ) {
            Text(
                text = "장소 추가",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        Button(
            onClick = onAddTrainClick,
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryLight
            )
        ) {
            Text(
                text = "기차 추가",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        IconButton(
            onClick = onEditClick,
            modifier = Modifier
                .size(52.dp)
                .background(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "편집",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

