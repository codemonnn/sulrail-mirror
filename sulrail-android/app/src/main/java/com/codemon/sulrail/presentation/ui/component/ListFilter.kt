package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 재사용 가능한 필터 칩 리스트 컴포넌트
 * 
 * @param T 필터 항목의 타입 (enum이나 data class 등)
 * @param items 필터 항목들의 리스트
 * @param selectedItem 현재 선택된 항목 (null이면 "전체" 선택됨)
 * @param onItemSelected 항목 선택 시 호출되는 콜백
 * @param itemToString 각 항목을 표시할 문자열로 변환하는 함수
 * @param allItemLabel "전체" 항목에 표시할 텍스트 (기본값: "전체")
 * @param modifier Modifier
 * @param showAllOption "전체" 옵션을 표시할지 여부 (기본값: true)
 * @param selectedContainerColor 선택된 칩의 배경색
 * @param selectedLabelColor 선택된 칩의 텍스트 색상
 * @param containerColor 선택되지 않은 칩의 배경색
 * @param labelColor 선택되지 않은 칩의 텍스트 색상
 * @param horizontalArrangement 수평 배치 방식
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> ListFilter(
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T?) -> Unit,
    itemToString: @Composable (T) -> String,
    modifier: Modifier = Modifier,
    allItemLabel: String = "전체",
    showAllOption: Boolean = true,
    selectedContainerColor: Color = MaterialTheme.colorScheme.primary,
    selectedLabelColor: Color = Color.White,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(8.dp)
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement
    ) {
        // "전체" 옵션 표시
        if (showAllOption) {
            item {
                FilterChip(
                    selected = selectedItem == null,
                    onClick = { onItemSelected(null) },
                    label = {
                        Text(
                            text = allItemLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selectedItem == null) selectedLabelColor else labelColor
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = selectedContainerColor,
                        containerColor = containerColor
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedItem == null,
                        borderColor = if (selectedItem == null) {
                            selectedContainerColor
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    )
                )
            }
        }
        
        // 개별 항목들
        items(items) { item ->
            val isSelected = selectedItem == item
            FilterChip(
                selected = isSelected,
                onClick = { onItemSelected(item) },
                label = {
                    Text(
                        text = itemToString(item),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) selectedLabelColor else labelColor
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = selectedContainerColor,
                    containerColor = containerColor
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) {
                        selectedContainerColor
                    } else {
                        MaterialTheme.colorScheme.outline
                    }
                )
            )
        }
    }
}

/**
 * 간단한 버전의 ListFilter (기본 스타일 사용)
 */
@Composable
fun <T> SimpleListFilter(
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T?) -> Unit,
    itemToString: (T) -> String,
    modifier: Modifier = Modifier,
    allItemLabel: String = "전체",
    showAllOption: Boolean = true
) {
    ListFilter(
        items = items,
        selectedItem = selectedItem,
        onItemSelected = onItemSelected,
        itemToString = itemToString,
        modifier = modifier,
        allItemLabel = allItemLabel,
        showAllOption = showAllOption,
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// 사용 예시:
/*
enum class Category { FOOD, PLACE, HOTEL }

@Composable
fun ExampleUsage() {
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    
    ListFilter(
        items = listOf(Category.FOOD, Category.PLACE, Category.HOTEL),
        selectedItem = selectedCategory,
        onItemSelected = { selectedCategory = it },
        itemToString = { category ->
            when (category) {
                Category.FOOD -> "음식점"
                Category.PLACE -> "명소"
                Category.HOTEL -> "숙소"
            }
        },
        allItemLabel = "전체"
    )
}
*/