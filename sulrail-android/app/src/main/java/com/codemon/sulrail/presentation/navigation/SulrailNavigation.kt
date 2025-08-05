package com.codemon.sulrail.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.codemon.sulrail.presentation.ui.screen.auth.RegisterScreen
import com.codemon.sulrail.presentation.ui.component.SulrailBottomNavigation
import com.codemon.sulrail.presentation.ui.screen.auth.LoginScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MateManagementScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MatePlanSelectScreen
import com.codemon.sulrail.presentation.ui.screen.mate.MateReviewScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleMainScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleCreateScreen
import com.codemon.sulrail.presentation.ui.screen.schedule.ScheduleDetailScreen

@Composable
fun SulrailNavigation() {
    val navController = rememberNavController()

    val tabScreens = listOf(
        Screen.Home.route, Screen.Schedule.route, Screen.Mate.route,
        Screen.Chat.route, Screen.Profile.route
    )

    val currentRoute = navController.currentBackStackEntryAsState()

    val shouldShowBottomBar by remember {
        derivedStateOf {
            currentRoute.value?.destination?.route in tabScreens
        }
    }

    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar) {
                SulrailBottomNavigation(navController = navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToSignup = { navController.navigate(Screen.Signup.route) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Signup.route) {
                RegisterScreen(
                    navController = navController,
                    onNavigateBack = { navController.popBackStack() })
            }

            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Schedule.route) { ScheduleScreen() }
            composable(Screen.Mate.route) { MateScreen(navController) }
            composable(Screen.Chat.route) { ChatScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }

            composable("schedule") {
//                ScheduleScreen()
                ScheduleMainScreen(
                    onNavigateToCreateSchedule = {
                        navController.navigate("schedule_create/false")
                    },
                    onNavigateToAiRecommendation = {
                        navController.navigate("schedule_create/true")
                    },
                    onNavigateToScheduleDetail = { scheduleId ->
                        navController.navigate("schedule_detail/${scheduleId}?title=내 일정&isFromScheduleMain=true")
                    }
                )
            }

            composable("schedule_create/{isAiMode}") { backStackEntry ->
                val isAiMode = backStackEntry.arguments?.getString("isAiMode")?.toBoolean() ?: false
                ScheduleCreateScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToScheduleDetail = { scheduleId, title ->
                        val isFromAi = if (isAiMode) "true" else "false"
                        navController.navigate("schedule_detail/$scheduleId?title=${title}&isFromAi=${isFromAi}&isFromScheduleMain=false")
                    },
                    isAiRecommendationMode = isAiMode
                )
            }

            composable("schedule_detail/{scheduleId}?title={title}&isFromAi={isFromAi}&isFromScheduleMain={isFromScheduleMain}") { backStackEntry ->
                val scheduleId = backStackEntry.arguments?.getString("scheduleId") ?: ""
                val title = backStackEntry.arguments?.getString("title") ?: ""
                val isFromAi = backStackEntry.arguments?.getString("isFromAi")?.toBoolean() ?: false
                val isFromScheduleMain =
                    backStackEntry.arguments?.getString("isFromScheduleMain")?.toBoolean() ?: false
                ScheduleDetailScreen(
                    scheduleId = scheduleId,
                    scheduleTitle = title,
                    isFromAiRecommendation = isFromAi,
                    isFromScheduleMain = isFromScheduleMain,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }

            // 동행
            composable("mate_plan_select") {
                MatePlanSelectScreen(navController)
            }

            composable("mate_management") {
                MateManagementScreen(navController)
            }

            composable(
                "mate_review/{mateRecruitmentId}",
                arguments = listOf(navArgument("mateRecruitmentId") { type = NavType.LongType })
            ) { 
                MateReviewScreen(
                    navController = navController,
                    onReviewComplete = { navController.popBackStack() }
                )
            }
        }
    }
}

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Signup : Screen("signup")
    data object Home : Screen("home")
    data object Schedule : Screen("schedule")
    data object Mate : Screen("mate")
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
fun MateScreen(navController: NavHostController) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            com.codemon.sulrail.presentation.ui.screen.mate.MateScreen(navController = navController)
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
