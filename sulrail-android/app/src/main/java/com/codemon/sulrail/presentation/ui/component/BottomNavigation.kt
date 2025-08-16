package com.codemon.sulrail.presentation.ui.component

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.screen.chat.ChatLobbyViewModel

// 네비게이션 아이템 데이터 클래스
data class BottomNavItem(
    val route: String,
    val titleRes: Int,
    val icon: Int,
    val hasNotification: Boolean = false,
    val notificationCount: Int = 0
)

// 네비게이션 아이템들 정의
val bottomNavItems = listOf(
    BottomNavItem(
        route = "home",
        titleRes = R.string.bottom_nav_home,
        icon = R.drawable.ic_home_unfill
    ),
    BottomNavItem(
        route = "schedule",
        titleRes = R.string.bottom_nav_schedule,
        icon = R.drawable.ic_schedule_fill
    ),
    BottomNavItem(
        route = "mate",
        titleRes = R.string.bottom_nav_mate,
        icon = R.drawable.ic_group_unfill
    ),
    BottomNavItem(
        route = "chat",
        titleRes = R.string.bottom_nav_chat,
        icon = R.drawable.ic_chat_unfill,
        hasNotification = true,
        notificationCount = 1
    ),
    BottomNavItem(
        route = "profile",
        titleRes = R.string.bottom_nav_profile,
        icon = R.drawable.ic_person_fill
    )
)

@Composable
fun SulrailBottomNavigation(
    modifier: Modifier = Modifier,
    navController: NavController,
    chatUnreadCount:  Int = 0,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navItems = bottomNavItems.map {
        if (it.route == "chat") it.copy(notificationCount = chatUnreadCount) else it
    }

    LaunchedEffect(chatUnreadCount) {
        Log.d("BottomNav", "BottomNavigation - chatUnreadCount=$chatUnreadCount")
    }

    Column(modifier = modifier) {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
        navItems.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                icon = {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = item.icon),
                            contentDescription = stringResource(id = item.titleRes),
                            modifier = Modifier.size(24.dp)
                        )

                        // 알림 배지
                        if (item.hasNotification && item.notificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 10.dp, y = (-10).dp)
                                    .size(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier.size(16.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = if (item.notificationCount > 99) "99+" else item.notificationCount.toString(),
                                            color = MaterialTheme.colorScheme.onError,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                label = {
                    Text(
                        text = stringResource(id = item.titleRes),
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                selected = isSelected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = Color.Transparent
                )
            )
        }
        }
    }
}

// Preview용 Bottom Navigation (NavController 없이)
@Composable
fun SulrailBottomNavigationPreview(
    modifier: Modifier = Modifier,
    selectedRoute: String = "home",
) {
    Column(modifier = modifier) {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
        bottomNavItems.forEach { item ->
            val isSelected = selectedRoute == item.route

            NavigationBarItem(
                icon = {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = item.icon),
                            contentDescription = stringResource(id = item.titleRes),
                            modifier = Modifier.size(24.dp)
                        )

                        // 알림 배지
                        if (item.hasNotification && item.notificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .offset(x = 10.dp, y = (-10).dp)
                                    .size(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    ),
                                    shape = CircleShape,
                                    modifier = Modifier.size(16.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = if (item.notificationCount > 9) "9+" else item.notificationCount.toString(),
                                            color = MaterialTheme.colorScheme.onError,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                label = {
                    Text(
                        text = stringResource(id = item.titleRes),
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                selected = isSelected,
                onClick = { /* Preview에서는 동작하지 않음 */ },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = Color.Transparent
                )
            )
        }
        }
    }
}

// Preview들
@Preview(showBackground = true, name = "홈 선택됨")
@Composable
fun SulrailBottomNavigationPreview1() {
    SulrailTheme {
        SulrailBottomNavigationPreview(selectedRoute = "home")
    }
}

// Preview들
@Preview(showBackground = true, name = "여행 선택됨")
@Composable
fun SulrailBottomNavigationPreview2() {
    SulrailTheme {
        SulrailBottomNavigationPreview(selectedRoute = "schedule")
    }
}

// Preview들
@Preview(showBackground = true, name = "동행 선택됨")
@Composable
fun SulrailBottomNavigationPreview3() {
    SulrailTheme {
        SulrailBottomNavigationPreview(selectedRoute = "mate")
    }
}

@Preview(showBackground = true, name = "채팅 선택됨 (알림 배지)")
@Composable
fun SulrailBottomNavigationPreview4() {
    SulrailTheme {
        SulrailBottomNavigationPreview(selectedRoute = "chat")
    }
}

// Preview들
@Preview(showBackground = true, name = "마이페이지 선택됨")
@Composable
fun SulrailBottomNavigationPreview5() {
    SulrailTheme {
        SulrailBottomNavigationPreview(selectedRoute = "profile")
    }
}

@Composable
fun MainScreen(
    navController: NavController
) {
    val chatLobbyVM: ChatLobbyViewModel = hiltViewModel()
    val lobbyState by chatLobbyVM.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(lobbyState.totalUnreadCount) {
        Log.d("MainScreen", "MainScreen - totalUnreadCount=${lobbyState.totalUnreadCount}")
    }

    Scaffold(
        bottomBar = {
            SulrailBottomNavigation(
                navController = navController,
                chatUnreadCount = lobbyState.totalUnreadCount
            )
        }
    ) { paddingValues ->
        // 메인 컨텐츠 영역
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            Text(
                text = when (currentRoute) {
                    "home" -> "홈 화면"
                    "schedule" -> "여행 화면"
                    "mate" -> "동행 화면"
                    "chat" -> "채팅 화면"
                    "profile" -> "마이페이지 화면"
                    else -> "알 수 없는 화면"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true, name = "전체 메인 스크린")
@Composable
fun MainScreenPreview() {
    SulrailTheme {
        val navController = rememberNavController()
        MainScreen(navController = navController)
    }
}