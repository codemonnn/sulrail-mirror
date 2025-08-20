package com.codemon.sulrail.presentation.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.codemon.sulrail.domain.entity.region.Region
import com.codemon.sulrail.domain.entity.region.Sido
import com.codemon.sulrail.domain.entity.region.Sigungu

/**
 * 지역 선택 박스 (BottomSheet 방식)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RegionBoxWithBottomSheet(
    selectedRegions: List<String>,
    region: Region?,
    onRegionSelected: (String, String) -> Unit, // regionCode, regionName
    modifier: Modifier = Modifier
) {
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }
    var expandedSections by remember { mutableStateOf(setOf<String>()) }

    val sortedSidos = region?.sds
        ?.sortedBy { it.sdName }
        ?: emptyList()

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { 
                showSheet = false
                expandedSections = emptySet()
            },
            sheetState = bottomSheetState,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "지역 선택",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                LazyColumn(
                    modifier = Modifier.heightIn(max = 500.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    sortedSidos.forEach { sido ->
                        item {
                            ExpandableSidoSection(
                                sido = sido,
                                isExpanded = sido.sdCode in expandedSections,
                                onToggle = {
                                    expandedSections = if (sido.sdCode in expandedSections) {
                                        expandedSections - sido.sdCode
                                    } else {
                                        expandedSections + sido.sdCode
                                    }
                                },
                                onSigunguSelected = { regionCode, regionName ->
                                    onRegionSelected(regionCode, regionName)
                                    showSheet = false
                                    expandedSections = emptySet()
                                }
                            )
                        }
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }

    Card(
        modifier = modifier
            .height(40.dp)
            .clickable { showSheet = true },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selectedRegions.isEmpty()) MaterialTheme.colorScheme.surfaceVariant 
                           else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (selectedRegions.isEmpty()) "지역 선택" else {
                        if (selectedRegions.size == 1) selectedRegions.first()
                        else "${selectedRegions.first()} 외 ${selectedRegions.size - 1}곳"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selectedRegions.isEmpty()) FontWeight.Normal else FontWeight.Medium,
                    color = if (selectedRegions.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant 
                           else MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ExpandableSidoSection(
    sido: Sido,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSigunguSelected: (String, String) -> Unit
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "rotation"
    )

    val isSpecialCity = sido.sggs.isEmpty() || sido.sdName.contains("특별시") || 
                       sido.sdName.contains("광역시") || sido.sdName.contains("특별자치시")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
    ) {
        Column {
            // 섹션 헤더 (시/도명)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        if (isSpecialCity) {
                            // 특별시/광역시인 경우 바로 선택
                            onSigunguSelected(sido.sdCode, sido.sdName)
                        } else {
                            // 도 단위인 경우 토글
                            onToggle()
                        }
                    },
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSpecialCity) sido.sdName else "${sido.sdName} (${sido.sggs.size}개)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    
                    if (!isSpecialCity) {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = if (isExpanded) "접기" else "펼치기",
                            modifier = Modifier.rotate(rotationAngle),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
            
            // 확장 가능한 시/군/구 목록 (도 단위만)
            if (!isSpecialCity && isExpanded) {
                sido.sggs.forEach { sigungu ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { 
                                val regionCode = sigungu.sggCode
                                val regionName = "${sido.sdName} ${sigungu.sggName}"
                                onSigunguSelected(regionCode, regionName)
                            },
                        color = Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sigungu.sggName,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    
                    // 시/군/구 사이 구분선 (마지막 제외)
                    if (sigungu != sido.sggs.last()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

