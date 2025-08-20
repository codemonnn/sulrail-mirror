package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.codemon.sulrail.domain.entity.Region

@Composable
fun RegionSelectionModal(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onRegionSelected: (Region) -> Unit,
    availableRegions: List<Region>,
    title: String = "지역 선택",
    selectedRegion: Region? = null
) {
    var searchText by remember { mutableStateOf("") }
    
    // 각 시도의 확장/축소 상태를 관리
    var expandedProvinces by remember { mutableStateOf(setOf<String>()) }
    
    // 검색어로 필터링된 지역 목록
    val filteredRegions = remember(availableRegions, searchText) {
        if (searchText.isBlank()) {
            availableRegions
        } else {
            availableRegions.filter { region ->
                region.sdName.contains(searchText, ignoreCase = true) ||
                region.sggName.contains(searchText, ignoreCase = true)
            }
        }
    }
    
    // 시도별로 그룹화
    val groupedRegions = remember(filteredRegions) {
        filteredRegions.groupBy { it.sdName }.toList().sortedBy { it.first }
    }
    
    // 검색 중일 때는 모든 시도를 자동 확장
    val shouldAutoExpand = searchText.isNotBlank()
    
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                usePlatformDefaultWidth = false
            )
        ) {
            (LocalView.current.parent as DialogWindowProvider)?.window?.setDimAmount(0.2f)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp)),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    // 헤더
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        IconButton(
                            onClick = onDismiss
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "닫기",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 검색바
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("지역명을 검색하세요") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "검색"
                            )
                        },
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 지역 목록 (시도별 그룹화)
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        groupedRegions.forEach { (provinceName, regions) ->
                            // 시도 헤더 (클릭 가능한 토글)
                            item {
                                ProvinceHeader(
                                    provinceName = provinceName,
                                    isExpanded = shouldAutoExpand || expandedProvinces.contains(provinceName),
                                    onToggle = {
                                        expandedProvinces = if (expandedProvinces.contains(provinceName)) {
                                            expandedProvinces - provinceName
                                        } else {
                                            expandedProvinces + provinceName
                                        }
                                    }
                                )
                            }
                            
                            // 해당 시도의 지역들 (확장된 경우에만 표시)
                            if (shouldAutoExpand || expandedProvinces.contains(provinceName)) {
                                items(regions) { region ->
                                    RegionItem(
                                        region = region,
                                        isSelected = selectedRegion?.regionId == region.regionId,
                                        onClick = {
                                            onRegionSelected(region)
                                        }
                                    )
                                }
                            }
                            
                            // 시도간 구분을 위한 여백
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProvinceHeader(
    provinceName: String,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() },
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = provinceName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Icon(
                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (isExpanded) "접기" else "펼치기",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun RegionItem(
    region: Region,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) 
            MaterialTheme.colorScheme.primaryContainer 
        else 
            MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isSelected) 
                MaterialTheme.colorScheme.primary 
            else 
                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // 시군구명이 있으면 시군구명을 주요 텍스트로, 없으면 시도명을 주요 텍스트로
            val displayText = if (region.sggName.isNotBlank()) {
                region.sggName
            } else {
                region.sdName
            }
            
            Text(
                text = displayText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = if (isSelected) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.onSurface
            )
            
            // 시군구명이 있으면 시도명을 부가 정보로 표시
            if (region.sggName.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = region.sdName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}