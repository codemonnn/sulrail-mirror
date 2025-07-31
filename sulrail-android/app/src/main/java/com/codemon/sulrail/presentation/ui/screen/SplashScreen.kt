package com.codemon.sulrail.presentation.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.viewmodel.AutoLoginViewModel

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit = {},
    onNavigateToMain: () -> Unit = {},
    viewModel: AutoLoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 자동 로그인 시도
    LaunchedEffect(Unit) {
        viewModel.performAutoLogin()
    }

    // 자동 로그인 결과에 따른 네비게이션
    LaunchedEffect(uiState.isAutoLoginSuccess, uiState.shouldShowLogin) {
        when {
            uiState.isAutoLoginSuccess -> {
                viewModel.clearAutoLoginSuccess()
                onNavigateToMain()
            }
            uiState.shouldShowLogin -> {
                onNavigateToLogin()
            }
        }
    }

    // 에러 메시지 처리
    uiState.errorMessage?.let { errorMessage ->
        LaunchedEffect(errorMessage) {
            // 에러 로그 출력 (실제 앱에서는 스낵바나 토스트로 표시)
            println("Auto login error: $errorMessage")
            viewModel.clearError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // 로고
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "설레일 로고",
                modifier = Modifier.size(120.dp)
            )

            // 앱 이름
            Text(
                text = "설레일",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )

            // 로딩 상태 표시
            if (uiState.isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "로그인 중...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 재시도 버튼 (네트워크 오류 시)
            if (uiState.shouldRetry) {
                Button(
                    onClick = { viewModel.retryAutoLogin() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "다시 시도",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SulrailTheme {
        SplashScreen()
    }
}