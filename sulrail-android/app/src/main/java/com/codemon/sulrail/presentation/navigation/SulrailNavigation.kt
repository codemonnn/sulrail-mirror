package com.codemon.sulrail.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.presentation.ui.screen.auth.RegisterScreen
import com.codemon.sulrail.presentation.ui.component.SulrailBottomNavigation
import com.codemon.sulrail.presentation.ui.screen.auth.LoginScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleMainScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleCreateScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailScreen

@Composable
fun SulrailNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignup = {
                    navController.navigate(Screen.Signup.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Signup.route) {
            RegisterScreen(
                navController = navController,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 메인 화면 (Bottom Navigation 포함)
        composable(Screen.Main.route) {
            MainScreenWithBottomNav()
        }

        // Bottom Navigation 탭들
        composable(Screen.Home.route) {
            HomeScreen()
        }

        composable(Screen.Schedule.route) {
            ScheduleScreen()
        }

        composable(Screen.Companion.route) {
            CompanionScreen()
        }

        composable(Screen.Chat.route) {
            ChatScreen()
        }

        composable(Screen.Profile.route) {
            ProfileScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenWithBottomNav() {
    val bottomNavController = rememberNavController()

    Scaffold(
        bottomBar = {
            SulrailBottomNavigation(navController = bottomNavController)
        }
    ) { paddingValues ->
        NavHost(
            navController = bottomNavController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") {
                HomeScreen()
            }
            composable("schedule") {
//                ScheduleScreen()
                ScheduleMainScreen(
                    onNavigateToCreateSchedule = {
                        bottomNavController.navigate("schedule_create/false")
                    },
                    onNavigateToAiRecommendation = {
                        bottomNavController.navigate("schedule_create/true")
                    },
                    onNavigateToScheduleDetail = { scheduleId ->
                        bottomNavController.navigate("schedule_detail/${scheduleId}?title=내 일정&isFromScheduleMain=true")
                    }
                )
            }
            composable("schedule_create/{isAiMode}") { backStackEntry ->
                val isAiMode = backStackEntry.arguments?.getString("isAiMode")?.toBoolean() ?: false
                ScheduleCreateScreen(
                    onNavigateBack = {
                        bottomNavController.popBackStack()
                    },
                    onNavigateToScheduleDetail = { scheduleId, title ->
                        val isFromAi = if (isAiMode) "true" else "false"
                        bottomNavController.navigate("schedule_detail/$scheduleId?title=${title}&isFromAi=${isFromAi}&isFromScheduleMain=false")
                    },
                    isAiRecommendationMode = isAiMode
                )
            }
            composable("schedule_detail/{scheduleId}?title={title}&isFromAi={isFromAi}&isFromScheduleMain={isFromScheduleMain}") { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getString("scheduleId") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: ""
                val isFromAi = backStackEntry.arguments?.getString("isFromAi")?.toBoolean() ?: false
                val isFromScheduleMain = backStackEntry.arguments?.getString("isFromScheduleMain")?.toBoolean() ?: false
                ScheduleDetailScreen(
                    scheduleId = scheduleId,
                    scheduleTitle = title,
                    isFromAiRecommendation = isFromAi,
                    isFromScheduleMain = isFromScheduleMain,
                    onNavigateBack = {
                        bottomNavController.popBackStack()
                    }
                )
            }
            composable("companion") {
                CompanionScreen()
            }
            composable("chat") {
                ChatScreen()
            }
            composable("profile") {
                ProfileScreen()
            }
        }
    }
}

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Signup : Screen("signup")
    data object Main : Screen("main")
    data object Home : Screen("home")
    data object Schedule : Screen("schedule")
    data object Companion : Screen("companion")
    data object Chat : Screen("chat")
    data object Profile : Screen("profile")
}

// 각 화면 컴포저블들
@Composable
fun HomeScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "설레일",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "특별한 기차 여행을 계획해보세요",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ScheduleScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "여행 계획",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "나만의 여행 일정을 세워보세요",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CompanionScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "동행",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "함께 여행할 동행을 찾아보세요",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ChatScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "채팅",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "동행자들과 대화를 나누세요",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ProfileScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "마이페이지",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "내 정보와 여행 기록을 확인하세요",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
