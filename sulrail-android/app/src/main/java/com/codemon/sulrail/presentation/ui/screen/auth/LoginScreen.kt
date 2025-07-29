package com.codemon.sulrail.presentation.ui.screen.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.PrimaryColor
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.theme.WantedSans
import com.codemon.sulrail.presentation.theme.White
import com.codemon.sulrail.presentation.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit = {},
    onNavigateToSignup: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel() // Hilt로 ViewModel 주입!
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }

    // ViewModel의 상태 관찰
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 로그인 성공 시 홈으로 이동
    LaunchedEffect(uiState.isLoginSuccess) {
        if (uiState.isLoginSuccess) {
            viewModel.clearLoginSuccess()
            onNavigateToHome()
        }
    }

    // 에러 메시지 표시
    uiState.errorMessage?.let { errorMessage ->
        LaunchedEffect(errorMessage) {
            // 에러 스낵바나 다이얼로그 표시 가능
            // 여기서는 콘솔 로그로 대체
            println("Login Error: $errorMessage")
            viewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // 상단 바
        TopAppBar(
            title = {
                Text(
                    text = "로그인",
                    fontFamily = WantedSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "뒤로가기"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White,
                titleContentColor = Color.Black,
                navigationIconContentColor = Color.Black
            )
        )

        // 로그인 폼
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 40.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // 로고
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

            Spacer(modifier = Modifier.height(40.dp))

            // 로그인 폼
            LoginForm(
                username = username,
                password = password,
                isPasswordVisible = isPasswordVisible,
                rememberMe = rememberMe,
                isLoading = uiState.isLoading, // 로딩 상태 전달
                onUsernameChange = { username = it },
                onPasswordChange = { password = it },
                onPasswordVisibilityToggle = { isPasswordVisible = !isPasswordVisible },
                onRememberMeChange = { rememberMe = it },
                onLoginClick = {
                    // ViewModel의 로그인 함수 호출
                    viewModel.basicLogin(username, password)
                },
                onSignupClick = onNavigateToSignup,
                onForgotPasswordClick = { /* TODO */ }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoginForm(
    username: String,
    password: String,
    isPasswordVisible: Boolean,
    rememberMe: Boolean,
    isLoading: Boolean, // 로딩 상태 추가
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onPasswordVisibilityToggle: () -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onLoginClick: () -> Unit,
    onSignupClick: () -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // ID 입력
        Text(
            text = "아이디",
            fontFamily = WantedSans,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            placeholder = {
                Text(
                    "아이디를 입력하세요",
                    fontFamily = WantedSans,
                    fontSize = 14.sp
                )
            },
            enabled = !isLoading, // 로딩 중에는 비활성화
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryColor,
                unfocusedBorderColor = Color.LightGray
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 비밀번호 입력
        Text(
            text = "비밀번호",
            fontFamily = WantedSans,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = {
                Text(
                    "비밀번호를 입력하세요",
                    fontFamily = WantedSans,
                    fontSize = 14.sp
                )
            },
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            enabled = !isLoading, // 로딩 중에는 비활성화
            trailingIcon = {
                IconButton(onClick = onPasswordVisibilityToggle) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (isPasswordVisible) "비밀번호 숨기기" else "비밀번호 보기"
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryColor,
                unfocusedBorderColor = Color.LightGray
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 로그인 유지
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = onRememberMeChange,
                enabled = !isLoading,
                colors = CheckboxDefaults.colors(checkedColor = PrimaryColor)
            )
            Text(
                text = "로그인 유지",
                fontFamily = WantedSans,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        // 로그인 버튼
        Button(
            onClick = onLoginClick,
            enabled = !isLoading, // 로딩 중에는 비활성화
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor)
        ) {
            if (isLoading) {
                // 로딩 중일 때 인디케이터 표시
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = "로그인",
                    fontFamily = WantedSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }

        // 회원가입
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TextButton(
                onClick = onSignupClick,
                enabled = !isLoading
            ) {
                Text(
                    text = "회원가입",
                    fontFamily = WantedSans,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    SulrailTheme {
        LoginScreen()
    }
}