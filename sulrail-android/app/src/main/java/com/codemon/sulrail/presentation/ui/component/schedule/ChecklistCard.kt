package com.codemon.sulrail.presentation.ui.component.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.domain.entity.schedule.checklist.ChecklistCategory
import com.codemon.sulrail.domain.entity.schedule.checklist.TravelChecklist
import com.codemon.sulrail.presentation.theme.SulrailTheme

/**
 * 체크리스트 카드 컴포넌트
 * 여행 준비 체크리스트를 카테고리별로 표시하는 카드 형태의 UI
 */
@Composable
fun ChecklistCard(
    category: ChecklistCategory,
    items: List<TravelChecklist>,
    onChecklistItemToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = getCategoryTitle(category),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )

            Spacer(modifier = Modifier.height(8.dp))

            items.forEach { item ->
                ChecklistItem(
                    item = item,
                    onToggle = { isCompleted ->
                        onChecklistItemToggle(item.id, isCompleted)
                    }
                )
                if (item != items.last()) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

/**
 * 개별 체크리스트 아이템 컴포넌트
 */
@Composable
private fun ChecklistItem(
    item: TravelChecklist,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isCompleted,
            onCheckedChange = onToggle,
            colors = CheckboxDefaults.colors(
                checkedColor = Color(0xFF2E7D32),
                checkmarkColor = Color.White,
                uncheckedColor = MaterialTheme.colorScheme.outline
            )
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            color = if (item.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null
        )
    }
}

/**
 * 카테고리 타이틀 변환 함수
 */
private fun getCategoryTitle(category: ChecklistCategory): String {
    return when (category) {
        ChecklistCategory.RESERVATION -> "예약 확인"
        ChecklistCategory.PREPARATION -> "준비물"
        ChecklistCategory.DOCUMENT -> "서류"
        ChecklistCategory.SAFETY -> "안전"
    }
}

@Preview(showBackground = true)
@Composable
fun ChecklistCardPreview() {
    SulrailTheme {
        val sampleItems = listOf(
            TravelChecklist(
                id = "1",
                title = "기차표 예약 확인",
                category = ChecklistCategory.RESERVATION,
                isCompleted = true
            ),
            TravelChecklist(
                id = "2", 
                title = "숙박 예약 확인",
                category = ChecklistCategory.RESERVATION,
                isCompleted = false
            ),
            TravelChecklist(
                id = "3",
                title = "여행 일정표 준비",
                category = ChecklistCategory.RESERVATION,
                isCompleted = false
            )
        )
        
        ChecklistCard(
            category = ChecklistCategory.RESERVATION,
            items = sampleItems,
            onChecklistItemToggle = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ChecklistCardPreparationPreview() {
    SulrailTheme {
        val sampleItems = listOf(
            TravelChecklist(
                id = "4",
                title = "여행용 가방",
                category = ChecklistCategory.PREPARATION,
                isCompleted = true
            ),
            TravelChecklist(
                id = "5",
                title = "충전기",
                category = ChecklistCategory.PREPARATION,
                isCompleted = true
            ),
            TravelChecklist(
                id = "6",
                title = "카메라",
                category = ChecklistCategory.PREPARATION,
                isCompleted = false
            ),
            TravelChecklist(
                id = "7",
                title = "세면도구",
                category = ChecklistCategory.PREPARATION,
                isCompleted = false
            )
        )
        
        ChecklistCard(
            category = ChecklistCategory.PREPARATION,
            items = sampleItems,
            onChecklistItemToggle = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ChecklistCardSingleItemPreview() {
    SulrailTheme {
        val sampleItems = listOf(
            TravelChecklist(
                id = "8",
                title = "신분증",
                category = ChecklistCategory.DOCUMENT,
                isCompleted = false
            )
        )
        
        ChecklistCard(
            category = ChecklistCategory.DOCUMENT,
            items = sampleItems,
            onChecklistItemToggle = { _, _ -> }
        )
    }
}