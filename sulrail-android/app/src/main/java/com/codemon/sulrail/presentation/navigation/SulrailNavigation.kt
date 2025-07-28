package com.codemon.sulrail.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.presentation.ui.auth.LoginScreen
import com.codemon.sulrail.presentation.ui.auth.SocialLoginScreen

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
                    // TODO: 카카오 로그인 처리 후 홈으로 이동
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.SocialLogin.route) { inclusive = true }
                    }
                },
                onGoogleLoginClick = {
                    // TODO: 구글 로그인 처리 후 홈으로 이동
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.SocialLogin.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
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

        composable(Screen.Home.route) {
            HomeScreen()
        }

        composable(Screen.Signup.route) {
            SignupScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

sealed class Screen(val route: String) {
    object SocialLogin : Screen("social_login")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
}

@Composable
fun HomeScreen() {
    androidx.compose.material3.Text("홈 화면")
}

@Composable
fun SignupScreen(onNavigateBack: () -> Unit) {
    androidx.compose.material3.Text("회원가입 화면")
}