package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.domain.entity.place.PlaceCategory
import com.codemon.sulrail.domain.entity.place.PlaceCategoryType
import com.codemon.sulrail.presentation.theme.SulrailTheme

/**
 * 장소 카테고리 필터링을 위한 수평 스크롤 가능한 탭 컴포넌트
 */
@Composable
fun CategoryFilterTabs(
    availableCategories: List<PlaceCategory>,
    selectedCategory: PlaceCategoryType,
    onCategorySelected: (PlaceCategoryType) -> Unit,
    modifier: Modifier = Modifier
) {
    // 전체 카테고리 포함한 완전한 카테고리 목록 생성
    val allCategories = remember(availableCategories) {
        listOf(
            CategoryTabItem(
                categoryType = PlaceCategoryType.ALL,
                displayName = "전체"
            )
        ) + availableCategories.map { category ->
            CategoryTabItem(
                categoryType = PlaceCategoryType.fromString(category.name),
                displayName = category.name
            )
        }
    }
    
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(allCategories) { categoryItem ->
            CategoryFilterTab(
                categoryItem = categoryItem,
                isSelected = categoryItem.categoryType == selectedCategory,
                onTabClick = { onCategorySelected(categoryItem.categoryType) }
            )
        }
    }
}

/**
 * 개별 카테고리 탭 컴포넌트
 */
@Composable
private fun CategoryFilterTab(
    categoryItem: CategoryTabItem,
    isSelected: Boolean,
    onTabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface
    }
    
    val textColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    
    val borderColor = if (isSelected) {
        Color.Transparent
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    }
    
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onTabClick() }
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            ),
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp)
    ) {
        Text(
            text = categoryItem.displayName,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = textColor
        )
    }
}

/**
 * 카테고리 탭 아이템 데이터 클래스
 */
private data class CategoryTabItem(
    val categoryType: PlaceCategoryType,
    val displayName: String
)

@Preview(showBackground = true)
@Composable
fun CategoryFilterTabsPreview() {
    SulrailTheme {
        val sampleCategories = listOf(
            PlaceCategory(1L, "명소"),
            PlaceCategory(2L, "가게"),
            PlaceCategory(3L, "음식점"),
            PlaceCategory(4L, "축제"),
            PlaceCategory(5L, "숙소"),
            PlaceCategory(6L, "시장")
        )
        
        var selectedCategory by remember { mutableStateOf(PlaceCategoryType.ALL) }
        
        CategoryFilterTabs(
            availableCategories = sampleCategories,
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it },
            modifier = Modifier.fillMaxWidth()
        )
    }
}