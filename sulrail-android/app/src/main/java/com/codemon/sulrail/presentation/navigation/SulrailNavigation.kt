package com.codemon.sulrail.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.presentation.theme.PrimaryColor
import com.codemon.sulrail.presentation.theme.WantedSans
import com.codemon.sulrail.presentation.ui.auth.RegisterScreen
import com.codemon.sulrail.presentation.ui.component.SulrailBottomNavigation
import com.codemon.sulrail.presentation.ui.screen.auth.LoginScreen
import com.codemon.sulrail.presentation.ui.screen.auth.SocialLoginScreen

@Composable
fun SulrailNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.SocialLogin.route
    ) {
        composable(Screen.SocialLogin.route) {
            SocialLoginScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route)
                },
                onKakaoLoginClick = {
                    // TODO: 카카오 로그인 처리 후 메인으로 이동
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.SocialLogin.route) { inclusive = true }
                    }
                },
                onGoogleLoginClick = {
                    // TODO: 구글 로그인 처리 후 메인으로 이동
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.SocialLogin.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.SocialLogin.route) { inclusive = true }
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
            SignupScreen(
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
                ScheduleScreen()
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
    data object SocialLogin : Screen("social_login")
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
                fontSize = 32.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )
            Text(
                text = "특별한 기차 여행을 계획해보세요",
                fontSize = 16.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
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
                fontSize = 32.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )
            Text(
                text = "나만의 여행 일정을 세워보세요",
                fontSize = 16.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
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
                fontSize = 32.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )
            Text(
                text = "함께 여행할 동행을 찾아보세요",
                fontSize = 16.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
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
                fontSize = 32.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )
            Text(
                text = "동행자들과 대화를 나누세요",
                fontSize = 16.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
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
                fontSize = 32.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )
            Text(
                text = "내 정보와 여행 기록을 확인하세요",
                fontSize = 16.sp,
                fontFamily = WantedSans,
                fontWeight = FontWeight.Medium,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun SignupScreen(onNavigateBack: () -> Unit) {
    RegisterScreen(onNavigateBack = onNavigateBack)
}

//@Composable
//fun SignupScreen(onNavigateBack: () -> Unit) {
//    Box(
//        modifier = Modifier.fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ) {
//        Column(
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//        ) {
//            Text(
//                text = "회원가입 화면",
//                fontSize = 24.sp,
//                fontFamily = WantedSans,
//                fontWeight = FontWeight.Bold,
//                color = PrimaryColor
//            )
//            Button(
//                onClick = onNavigateBack,
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = PrimaryColor
//                )
//            ) {
//                Text(
//                    text = "뒤로 가기",
//                    fontFamily = WantedSans,
//                    fontWeight = FontWeight.Medium
//                )
//            }
//        }
//    }
//}