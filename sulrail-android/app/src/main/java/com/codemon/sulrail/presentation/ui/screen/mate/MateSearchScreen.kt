package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.mate.GenderFilter
import com.codemon.sulrail.domain.entity.mate.MateRecruitment
import com.codemon.sulrail.presentation.theme.SulrailTheme
import kotlinx.coroutines.launch
import java.time.LocalDateTime

@Composable
fun MateSearchScreen(
    navController: NavController,
    viewModel: MateSearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    MateFilterDrawer(
                        viewModel = viewModel,
                        onCloseDrawer = {
                            coroutineScope.launch {
                                drawerState.close()
                            }
                        }
                    )
                }
            },
            gesturesEnabled = true,
            modifier = Modifier.fillMaxSize()
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                MateSearchScreenContent(
                    uiState = uiState,
                    onBackClick = { navController.popBackStack() },
                    onFilterClick = {
                        coroutineScope.launch { drawerState.open() }
                    },
                    onBookmarkToggle = { viewModel.toggleBookmarkFilter() },
                    onMateClick = { recruitment ->
                        navController.navigate("mate_detail/${recruitment.mateRecruitmentId}")
                    },
                    onBookmarkClick = viewModel::toggleBookmark
                )
            }
        }
    }
}

@Composable
private fun MateSearchScreenContent(
    uiState: MateSearchUiState,
    onBackClick: () -> Unit,
    onFilterClick: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onMateClick: (MateRecruitment) -> Unit,
    onBookmarkClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        MateSearchHeader(
            uiState = uiState,
            onBackClick = onBackClick,
            onFilterClick = onFilterClick,
            onBookmarkToggle = onBookmarkToggle
        )
        
        MateSearchContentArea(
            uiState = uiState,
            onMateClick = onMateClick,
            onBookmarkClick = onBookmarkClick
        )
    }
}

@Composable
private fun MateSearchHeader(
    uiState: MateSearchUiState,
    onBackClick: () -> Unit,
    onFilterClick: () -> Unit,
    onBookmarkToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary,
                        Color(0xFFB2CCFF)
                    )
                ),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_left_fill),
                        contentDescription = "뒤로가기",
                    )
                }
                Row {
                    IconButton(onClick = onFilterClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_filter_fill),
                            contentDescription = "필터",
                        )
                    }
                    IconButton(onClick = onBookmarkToggle) {
                        Icon(
                            painter = painterResource(id = if (uiState.isBookmarkOnly) R.drawable.ic_bookmark_fill else R.drawable.ic_bookmark_unfill),
                            contentDescription = "북마크",
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "동행 찾기",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "함께 여행할 친구를 찾아보세요",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun MateSearchContentArea(
    uiState: MateSearchUiState,
    onMateClick: (MateRecruitment) -> Unit,
    onBookmarkClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 0.dp, vertical = 4.dp)
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            if (uiState.recruitments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (uiState.isBookmarkOnly) "북마크한 동행이 없습니다." else "현재 게시된 동행이 없습니다.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                MateCardList(
                    recruitments = uiState.recruitments,
                    onMateClick = onMateClick,
                    onBookmarkClick = onBookmarkClick
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MateSearchScreenPreview() {
    SulrailTheme {
        MateSearchScreenContent(
            uiState = MateSearchUiState(
                recruitments = listOf(
                    MateRecruitment(
                        mateRecruitmentId = 1L,
                        title = "제주도 3박 4일 힐링 여행",
                        image = "",
                        startDate = LocalDateTime.now(),
                        endDate = LocalDateTime.now().plusDays(3),
                        regionNames = listOf("제주도"),
                        genderFilter = GenderFilter.MALE,
                        leftSeat = 2,
                        maxPeople = 4,
                        bookmark = false
                    ),
                    MateRecruitment(
                        mateRecruitmentId = 2L,
                        title = "부산 감천문화마을 투어",
                        image = "",
                        startDate = LocalDateTime.now().plusDays(7),
                        endDate = LocalDateTime.now().plusDays(9),
                        regionNames = listOf("부산"),
                        genderFilter = GenderFilter.FEMALE,
                        leftSeat = 3,
                        maxPeople = 6,
                        bookmark = true
                    ),
                    MateRecruitment(
                        mateRecruitmentId = 3L,
                        title = "강릉 바다와 커피 한 잔",
                        image = "",
                        startDate = LocalDateTime.now().plusDays(14),
                        endDate = LocalDateTime.now().plusDays(16),
                        regionNames = listOf("강릉"),
                        genderFilter = GenderFilter.ANY,
                        leftSeat = 7,
                        maxPeople = 10,
                        bookmark = false
                    )
                ),
                isLoading = false,
                isBookmarkOnly = false,
                errorMessage = null
            ),
            onBackClick = {},
            onFilterClick = {},
            onBookmarkToggle = {},
            onMateClick = {},
            onBookmarkClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MateSearchScreenEmptyPreview() {
    SulrailTheme {
        MateSearchScreenContent(
            uiState = MateSearchUiState(
                recruitments = emptyList(),
                isLoading = false,
                isBookmarkOnly = true,
                errorMessage = null
            ),
            onBackClick = {},
            onFilterClick = {},
            onBookmarkToggle = {},
            onMateClick = {},
            onBookmarkClick = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MateSearchScreenLoadingPreview() {
    SulrailTheme {
        MateSearchScreenContent(
            uiState = MateSearchUiState(
                recruitments = emptyList(),
                isLoading = true,
                isBookmarkOnly = false,
                errorMessage = null
            ),
            onBackClick = {},
            onFilterClick = {},
            onBookmarkToggle = {},
            onMateClick = {},
            onBookmarkClick = {}
        )
    }
}