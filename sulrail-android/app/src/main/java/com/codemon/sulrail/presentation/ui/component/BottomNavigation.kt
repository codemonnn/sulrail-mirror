package com.codemon.sulrail.presentation.ui.component

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.ui.draw.shadow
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
    val notificationCount: Int = 0,
    val isAddButton: Boolean = false
)

// 네비게이션 아이템들 정의
val bottomNavItems = listOf(
    BottomNavItem(
        route = "schedule",
        titleRes = R.string.bottom_nav_schedule,
        icon = R.drawable.ic_schedule_fill
    ),
    BottomNavItem(
        route = "mate",
        titleRes = R.string.bottom_nav_mate,
        icon = R.drawable.ic_group_fill
    ),
    BottomNavItem(
        route = "schedule_method_select",
        titleRes = R.string.bottom_nav_add_schedule,
        icon = R.drawable.ic_add_fill,
        isAddButton = true
    ),
    BottomNavItem(
        route = "chat",
        titleRes = R.string.bottom_nav_chat,
        icon = R.drawable.ic_chat_fill,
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
        navItems.forEach { item ->
            val isSelected = currentRoute == item.route

            NavigationBarItem(
                icon = {
                    if (item.isAddButton) {
                        // + 버튼 특별 디자인 - 강조된 원형 버튼
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(
                                    elevation = 2.dp,
                                    shape = CircleShape
                                )
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(id = item.titleRes),
                                modifier = Modifier.size(28.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    } else {
                        // 일반 아이템들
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
                    }
                },
                label = {
                    if (!item.isAddButton) {
                        Text(
                            text = stringResource(id = item.titleRes),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                selected = isSelected && !item.isAddButton,
                onClick = {
                    if (item.isAddButton) {
                        // + 버튼은 ScheduleMethodSelectScreen으로 이동
                        navController.navigate("schedule_method_select")
                    } else if (currentRoute != item.route) {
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

// Preview용 Bottom Navigation
@Composable
fun SulrailBottomNavigationPreview(
    modifier: Modifier = Modifier,
    selectedRoute: String = "home",
) {
    Column(modifier = modifier) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
        bottomNavItems.forEach { item ->
            val isSelected = selectedRoute == item.route

            NavigationBarItem(
                icon = {
                    if (item.isAddButton) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(
                                    elevation = 2.dp,
                                    shape = CircleShape
                                )
                                .background(
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(id = item.titleRes),
                                modifier = Modifier.size(28.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    } else {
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
                    }
                },
                label = {
                    if (!item.isAddButton) {
                        Text(
                            text = stringResource(id = item.titleRes),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                selected = isSelected && !item.isAddButton,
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
@Preview(showBackground = true, name = "여행 선택됨")
@Composable
fun SulrailBottomNavigationPreview1() {
    SulrailTheme {
        SulrailBottomNavigationPreview(selectedRoute = "schedule")
    }
}

// Preview들
@Preview(showBackground = true, name = "동행 선택됨")
@Composable
fun SulrailBottomNavigationPreview2() {
    SulrailTheme {
        SulrailBottomNavigationPreview(selectedRoute = "mate")
    }
}

// Preview들
@Preview(showBackground = true, name = "+ 버튼 강조")
@Composable
fun SulrailBottomNavigationPreview3() {
    SulrailTheme {
        SulrailBottomNavigationPreview(selectedRoute = "schedule_method_select")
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