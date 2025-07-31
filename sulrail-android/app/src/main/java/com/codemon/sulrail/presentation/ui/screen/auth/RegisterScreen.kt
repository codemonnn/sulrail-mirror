package com.codemon.sulrail.presentation.ui.screen.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.collectAsState

import androidx.compose.ui.platform.LocalContext
import android.content.Context
import android.widget.Toast

import com.codemon.sulrail.presentation.theme.PrimaryColor
import com.codemon.sulrail.presentation.theme.Error
import com.codemon.sulrail.presentation.theme.Success
import com.codemon.sulrail.presentation.theme.Typography
import com.codemon.sulrail.presentation.viewmodel.RegisterViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar

import java.util.UUID
import java.util.Calendar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import com.codemon.sulrail.R
import androidx.core.content.edit
import androidx.navigation.NavHostController
import com.codemon.sulrail.presentation.navigation.Screen

/**
 * 드롭다운 메뉴 박스
 */
@Composable
fun <T> DropdownMenuBox(
    label: String,
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Box(
            modifier = Modifier
                .width(100.dp)
                .clickable { expanded = true }
                .border(
                    width = 1.dp,
                    color = Color.Gray,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedItem?.toString() ?: label,
                    color = Color.Black
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_expand_all_fill),
                    contentDescription = "드롭다운",
                    tint = Color.Gray,
                    modifier = Modifier
                        .size(16.dp)
                        .offset(x = 4.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .height(200.dp)
                .background(Color.White)
        ) {
            items.forEach {
                DropdownMenuItem(
                    text = { Text(it.toString()) },
                    onClick = {
                        onItemSelected(it)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * 화면
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navController: NavHostController,
    onNavigateBack: () -> Unit = {}
) {

    // 스크롤 상태, viewModel
    val scrollState = rememberScrollState()
    val viewModel: RegisterViewModel = hiltViewModel()

    // id, id 유효성 검증, 비밀번호, 비밀번호 확인
    var id by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    val isIdAvailable by viewModel.isIdAvailable.collectAsState()

    // 전화번호, 인증코드 관련
    var phoneNumber by remember { mutableStateOf("") }
    var verificationCode by remember { mutableStateOf("") }
    var isCodeSent by remember { mutableStateOf(false) }
    val isPhoneVerified by viewModel.isPhoneVerified.collectAsState()

    // 닉네임, 닉네임 유효성 검증
    var nickname by remember { mutableStateOf("") }
    val isNicknameAvailable by viewModel.isNicknameAvailable.collectAsState()

    // 이름, 성별
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf<String?>(null) }

    // 연월일 박스 관련
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val years = (currentYear downTo 1900).toList()
    val months = (1..12).toList()
    val days = (1..31).toList()
    var birthday by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var selectedMonth by remember { mutableStateOf<Int?>(null) }
    var selectedDay by remember { mutableStateOf<Int?>(null) }

    // MBTI
    val mbtiList = listOf(
        "ISTJ", "ISFJ", "INFJ", "INTJ",
        "ISTP", "ISFP", "INFP", "INTP",
        "ESTP", "ESFP", "ENFP", "ENTP",
        "ESTJ", "ESFJ", "ENFJ", "ENTJ"
    )
    var selectedMbti by remember { mutableStateOf<String?>(null) }

    // key 값 저장 관련
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("auth", Context.MODE_PRIVATE)
    val cachedKey by viewModel.cachedKey.collectAsState()

    // 회원가입 결과 저장 (true, false)
    val signUpResult by viewModel.signUpResult.collectAsState()

    // 회원가입 성공 시 로그인 페이지로 이동.
    LaunchedEffect(signUpResult) {
        if (signUpResult == true) {
            Toast.makeText(context, "회원가입이 완료되었습니다!", Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Signup.route) { inclusive = true }
            }
        }
    }

    Scaffold(
        // top app bar
        topBar = {
            CenterAlignedAppBar(
                title = "회원가입",
                onNavigationClick = onNavigateBack
            )
        },

        // 회원가입 버튼
        bottomBar = {
            Button(
                onClick = {
                    viewModel.signUp(
                        username = id,
                        password = password,
                        nickname = nickname,
                        name = name,
                        phoneNumber = phoneNumber,
                        gender = if (gender == "남성") "MALE" else "FEMALE",
                        birthDate = birthday,
                        mbti = selectedMbti,
                        introduction = null,
                        profile = null,
                        key = cachedKey ?: ""
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = id.isNotBlank() && isIdAvailable == true &&
                        nickname.isNotBlank() && isNicknameAvailable == true &&
                        password.length in 8..20 &&
                        password == confirmPassword &&
                        phoneNumber.isNotBlank() && isPhoneVerified == true &&
                        gender != null &&
                        selectedYear != null && selectedMonth != null && selectedDay != null
            ) {
                Text("회원가입")
            }
        }

    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // id
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = id,
                    onValueChange = {
                        id = it
                        viewModel.resetIdAvailability()
                    },
                    label = { Text("아이디") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    val newKey = UUID.randomUUID().toString() + "-$id" // 멱등 키
                    viewModel.checkUsernameUnique(
                        username = id,
                        key = newKey
                    )
                    prefs.edit { putString("key", newKey) }
                }) {
                    Text("중복체크")
                }
            }

            when (isIdAvailable) {
                true -> Text("사용 가능한 아이디입니다.", color = Success)
                false -> Text("이미 사용 중인 아이디입니다.", color = Error)
                null -> {}
            }

            // 비밀번호
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("비밀번호") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            Text("영문 대, 소문자, 특수문자(~!@#$%^*()_+), 숫자 포함 8~20자", fontSize = 12.sp)

            // 비밀번호 확인
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("비밀번호 확인") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                        Icon(
                            imageVector = if (isConfirmPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            if (confirmPassword.isNotEmpty() && password != confirmPassword) {
                Text("비밀번호가 일치하지 않습니다.", color = Error)
            }

            // 전화번호
            if (!cachedKey.isNullOrEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text("전화번호") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        viewModel.sendVerificationCode(phoneNumber)
                        isCodeSent = true
                    }) {
                        Text("본인 인증")
                    }
                }
                Text("- 없이 숫자만", fontSize = 12.sp)
            }

            // 인증 코드 입력
            if (isCodeSent) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = verificationCode,
                        onValueChange = { verificationCode = it },
                        label = { Text("인증 코드 입력") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        viewModel.verifyCode(
                            phone = phoneNumber,
                            code = verificationCode,
                            username = id,
                            password = password
                        )
                    }) {
                        Text("인증 확인")
                    }
                    }
                when (isPhoneVerified) {
                    true -> Text("인증에 성공했습니다.", color = Success)
                    false -> Text("인증에 실패했습니다.", color = Error)
                    else -> {}
                }
            }

            // 전화번호 인증 후 추가 정보 입력
            if (isPhoneVerified == true) {
                // 이름
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("이름") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // 닉네임
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = nickname,
                        onValueChange = {
                            nickname = it
                            viewModel.resetNicknameAvailability()
                        },
                        label = { Text("닉네임") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        viewModel.checkNicknameUnique(nickname)
                    }) {
                        Text("중복체크")
                    }
                }
                when (isNicknameAvailable) {
                    true -> Text("사용 가능한 닉네임입니다.", color = Success)
                    false -> Text("이미 사용 중인 닉네임입니다.", color = Error)
                    null -> {}
                }

                // 성별
                Text("성별", style = Typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { gender = "남성" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (gender == "남성") PrimaryColor else Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("남성", color = Color.White)
                    }
                    Button(
                        onClick = { gender = "여성" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (gender == "여성") PrimaryColor else Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("여성", color = Color.White)
                    }
                }

                // 연월일 드롭다운 메뉴
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("생년월일", style = Typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownMenuBox(
                            label = "년",
                            items = years,
                            selectedItem = selectedYear,
                            onItemSelected = { selectedYear = it }
                        )
                        DropdownMenuBox(
                            label = "월",
                            items = months,
                            selectedItem = selectedMonth,
                            onItemSelected = { selectedMonth = it }
                        )
                        DropdownMenuBox(
                            label = "일",
                            items = days,
                            selectedItem = selectedDay,
                            onItemSelected = { selectedDay = it }
                        )
                    }
                    if (selectedYear != null && selectedMonth != null && selectedDay != null) {
                        birthday = "%04d-%02d-%02d".format(selectedYear, selectedMonth, selectedDay)
                    }
                }

                // MBTI
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("MBTI", style = Typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownMenuBox(
                            label = "선택",
                            items = mbtiList,
                            selectedItem = selectedMbti,
                            onItemSelected = { selectedMbti = it }
                        )
                    }
                }
            }
        }
    }
}