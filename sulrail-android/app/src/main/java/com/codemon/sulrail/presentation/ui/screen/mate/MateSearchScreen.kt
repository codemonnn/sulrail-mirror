package com.codemon.sulrail.presentation.ui.screen.mate

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarWithTwoActions
import kotlinx.coroutines.launch

@Composable
fun MateSearchScreen(
    navController: NavController,
    viewModel: MateSearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // 에러 메시지 표시
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }
    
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
            gesturesEnabled = true
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Scaffold(
                    topBar = {
                        CenterAlignedAppBarWithTwoActions(
                            title = "동행 찾기",
                            onNavigationClick = { navController.popBackStack() },
                            firstActionIcon = R.drawable.ic_filter_fill,
                            onFirstActionClick = {
                                coroutineScope.launch {
                                    drawerState.open()
                                }
                            },
                            firstActionContentDescription = "필터",
                            secondActionIcon = if (uiState.isBookmarkOnly) R.drawable.ic_favorite_fill else R.drawable.ic_favorite_unfill,
                            onSecondActionClick = {
                                viewModel.toggleBookmarkFilter()
                            },
                            secondActionContentDescription = "북마크"
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(top = paddingValues.calculateTopPadding())
                    ) {
                        
                        // 로딩 상태 또는 동행 리스트
                        if (uiState.isLoading) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        } else {
                            if (uiState.recruitments.isEmpty()) {
                                // 빈 상태 표시
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (uiState.isBookmarkOnly) "북마크한 동행이 없습니다." else "동행이 없습니다.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                MateCardList(
                                    recruitments = uiState.recruitments,
                                    onMateClick = { recruitment ->
                                        navController.navigate("mate_detail/${recruitment.mateRecruitmentId}")
                                    },
                                    onBookmarkClick = viewModel::toggleBookmark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}