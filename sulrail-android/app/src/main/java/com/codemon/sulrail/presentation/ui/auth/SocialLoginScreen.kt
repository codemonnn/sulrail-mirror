package com.codemon.sulrail.presentation.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.PrimaryColor
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.theme.WantedSans
import com.codemon.sulrail.presentation.theme.White
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codemon.sulrail.presentation.viewmodel.LoginViewModel

@Composable
fun SocialLoginScreen(
    onNavigateToLogin: () -> Unit = {},
    onKakaoLoginClick: () -> Unit = {},
    onGoogleLoginClick: () -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel()
) {
    // ViewModel 상태 관찰
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 로그인 성공 시 처리
    LaunchedEffect(uiState.isLoginSuccess) {
        if (uiState.isLoginSuccess) {
            viewModel.clearLoginSuccess()
            onKakaoLoginClick() // 임시로 콜백 호출
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 로고 섹션
        LogoSection()

        Spacer(modifier = Modifier.height(100.dp))

        // 소셜 로그인 버튼들
        SocialLoginButtons(
            isLoading = uiState.isLoading,
            onKakaoLoginClick = { viewModel.socialLogin("kakao") },
            onGoogleLoginClick = { viewModel.socialLogin("google") },
            onNavigateToLogin = onNavigateToLogin
        )
    }
}

@Composable
private fun LogoSection() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 로고 이미지
        Box(
            modifier = Modifier
                .size(160.dp)
                .background(color = White),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "설레일 로고",
                modifier = Modifier.size(160.dp)
            )
        }
    }
}

@Composable
private fun SocialLoginButtons(
    isLoading: Boolean = false,
    onKakaoLoginClick: () -> Unit,
    onGoogleLoginClick: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 카카오 로그인
        Button(
            onClick = onKakaoLoginClick,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE500))
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "카카오 계정으로 로그인하기",
                    fontFamily = WantedSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }
        }

        // 구글 로그인
        OutlinedButton(
            onClick = onGoogleLoginClick,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "Google 계정으로 로그인하기",
                    fontFamily = WantedSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 구분선
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Divider(
                modifier = Modifier.weight(1f),
                color = Color.LightGray
            )
            Text(
                text = "또는",
                fontFamily = WantedSans,
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Divider(
                modifier = Modifier.weight(1f),
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 일반 로그인/회원가입
        OutlinedButton(
            onClick = onNavigateToLogin,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                width = 2.dp,
                brush = androidx.compose.ui.graphics.SolidColor(PrimaryColor)
            ),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryColor)
        ) {
            Text(
                text = "일반 로그인 / 회원가입",
                fontFamily = WantedSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = PrimaryColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SocialLoginScreenPreview() {
    SulrailTheme {
        SocialLoginScreen()
    }
}