package com.codemon.sulrail.presentation.ui.component.test

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.codemon.sulrail.presentation.theme.SulrailTheme

@Composable
fun ColorTestScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = "설레일 색상 테스트",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "실제 UI 컴포넌트에서 색상이 어떻게 보이는지 확인해보세요",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 버튼 색상 테스트
        ButtonColorSection()
        
        // 카드와 Surface 색상 테스트
        CardColorSection()
        
        // 텍스트 색상 테스트
        TextColorSection()
        
        // 상태별 컴포넌트 테스트
        StateComponentSection()
        
        // 알림 및 배지 색상 테스트
        NotificationColorSection()

        // 하단 여백
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ButtonColorSection() {
    SectionCard(
        title = "버튼 색상 테스트",
        description = "다양한 버튼 스타일의 색상 적용"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Primary")
                }
                OutlinedButton(
                    onClick = { },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Outlined")
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = { },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Tonal")
                }
                TextButton(
                    onClick = { },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Text")
                }
            }
            
            // 아이콘 버튼들
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { }) {
                    Icon(Icons.Default.Favorite, contentDescription = null)
                }
                FilledIconButton(onClick = { }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
                FilledTonalIconButton(onClick = { }) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                }
                OutlinedIconButton(onClick = { }) {
                    Icon(Icons.Default.Share, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun CardColorSection() {
    SectionCard(
        title = "카드 및 Surface 색상",
        description = "다양한 elevation과 container 색상"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 다양한 elevation의 카드들
            repeat(3) { index ->
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.elevatedCardElevation(
                        defaultElevation = (index + 1) * 2.dp
                    ),
                    colors = when(index) {
                        0 -> CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                        1 -> CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                        else -> CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when(index) {
                                0 -> "Surface (${(index + 1) * 2}dp elevation)"
                                1 -> "Surface Container (${(index + 1) * 2}dp elevation)"
                                else -> "Surface Container High (${(index + 1) * 2}dp elevation)"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TextColorSection() {
    SectionCard(
        title = "텍스트 색상",
        description = "다양한 텍스트 색상과 타이포그래피"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Primary 색상 텍스트",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Secondary 색상 텍스트",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Surface 위 기본 텍스트 (onSurface)",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Surface 위 보조 텍스트 (onSurfaceVariant)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "오류 텍스트 (error)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun StateComponentSection() {
    SectionCard(
        title = "상태별 컴포넌트",
        description = "활성화/비활성화 상태의 컴포넌트들"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 체크박스
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = true, onCheckedChange = { })
                    Text("체크됨", modifier = Modifier.padding(start = 8.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = false, onCheckedChange = { })
                    Text("체크 안됨", modifier = Modifier.padding(start = 8.dp))
                }
            }
            
            // 라디오 버튼
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = true, onClick = { })
                    Text("선택됨", modifier = Modifier.padding(start = 8.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = false, onClick = { })
                    Text("선택 안됨", modifier = Modifier.padding(start = 8.dp))
                }
            }
            
            // 스위치
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = true, onCheckedChange = { })
                    Text("켜짐", modifier = Modifier.padding(start = 8.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = false, onCheckedChange = { })
                    Text("꺼짐", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun NotificationColorSection() {
    SectionCard(
        title = "알림 및 배지",
        description = "알림, 배지, 상태 표시 색상"
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 배지들
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.error
                ) {
                    Text("9+", color = MaterialTheme.colorScheme.onError)
                }
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Text("NEW", color = MaterialTheme.colorScheme.onPrimary)
                }
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary
                ) {
                    Text("3", color = MaterialTheme.colorScheme.onSecondary)
                }
            }
            
            // 상태 칩들
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { },
                    label = { Text("성공") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
                AssistChip(
                    onClick = { },
                    label = { Text("경고") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                )
                AssistChip(
                    onClick = { },
                    label = { Text("오류") },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                )
            }
            
            // 알림 카드 예시
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    ) {
                        Text(
                            text = "새 알림",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "알림 내용입니다",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Preview(showBackground = true, name = "색상 테스트 화면")
@Composable
fun ColorTestScreenPreview() {
    SulrailTheme {
        ColorTestScreen()
    }
}

@Preview(showBackground = true, name = "다크 테마 색상 테스트")
@Composable
fun ColorTestScreenDarkPreview() {
    SulrailTheme(darkTheme = true) {
        ColorTestScreen()
    }
}