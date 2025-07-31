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
import android.widget.Toast

import com.codemon.sulrail.presentation.theme.primaryLight
import com.codemon.sulrail.presentation.theme.errorLight
import com.codemon.sulrail.presentation.theme.success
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
import androidx.compose.ui.res.stringResource
import com.codemon.sulrail.R
import androidx.navigation.NavHostController
import com.codemon.sulrail.presentation.navigation.Screen

import com.codemon.sulrail.presentation.viewmodel.TokenManagerViewModel
import kotlinx.coroutines.launch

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
                    contentDescription = stringResource(R.string.dropdown),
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
    val tokenManagerViewModel: TokenManagerViewModel = hiltViewModel()
    val coroutineScope = rememberCoroutineScope()
    val cachedKey by tokenManagerViewModel.key.collectAsState()
    LaunchedEffect(Unit) {
        tokenManagerViewModel.clearKey()
    }

    // 회원가입 결과 저장 (true, false)
    val signUpResult by viewModel.signUpResult.collectAsState()

    // 회원가입 성공 시 로그인 페이지로 이동.
    LaunchedEffect(signUpResult) {
        if (signUpResult == true) {
            Toast.makeText(context, context.getString(R.string.sign_up_success), Toast.LENGTH_SHORT).show()
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Signup.route) { inclusive = true }
            }
        }
    }

    Scaffold(
        // top app bar
        topBar = {
            CenterAlignedAppBar(
                title = stringResource(R.string.sign_up),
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
                        gender = if (gender == context.getString(R.string.male_kr)
                            ) context.getString(R.string.male_en)
                        else context.getString(R.string.female_en),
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
                Text(stringResource(R.string.sign_up))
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
                    label = { Text(stringResource(R.string.id)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    val newKey = UUID.randomUUID().toString() + "-$id"
                    viewModel.checkUsernameUnique(username = id, key = newKey)
                    coroutineScope.launch {
                        tokenManagerViewModel.saveKey(newKey)
                    }
                }) {
                    Text(stringResource(R.string.is_duplicated))
                }
            }

            when (isIdAvailable) {
                true -> Text(stringResource(R.string.id_dup_false), color = success)
                false -> Text(stringResource(R.string.id_dup_true), color = errorLight)
                null -> {}
            }

            // 비밀번호
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.password)) },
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
            Text(stringResource(R.string.password_rule), fontSize = 12.sp)

            // 비밀번호 확인
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text(stringResource(R.string.password_confirm)) },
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
                Text(stringResource(R.string.password_confirm_false), color = errorLight)
            }

            // 전화번호
            if (!cachedKey.isNullOrEmpty() && isIdAvailable == true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = phoneNumber,
                        onValueChange = { phoneNumber = it },
                        label = { Text(stringResource(R.string.phone)) },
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
                        Text(stringResource(R.string.identification))
                    }
                }
                Text(stringResource(R.string.phone_without_hyphen), fontSize = 12.sp)
            }

            // 인증 코드 입력
            if (isCodeSent) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = verificationCode,
                        onValueChange = { verificationCode = it },
                        label = { Text(stringResource(R.string.submit_id_code)) },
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
                        Text(stringResource(R.string.is_identified))
                    }
                    }
                when (isPhoneVerified) {
                    true -> Text(stringResource(R.string.is_identified_true), color = success)
                    false -> Text(stringResource(R.string.is_identified_false), color = errorLight)
                    else -> {}
                }
            }

            // 전화번호 인증 후 추가 정보 입력
            if (isPhoneVerified == true) {
                // 이름
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.name)) },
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
                        label = { Text(stringResource(R.string.nickname)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        viewModel.checkNicknameUnique(nickname)
                    }) {
                        Text(stringResource(R.string.is_duplicated))
                    }
                }
                when (isNicknameAvailable) {
                    true -> Text(stringResource(R.string.nickname_dup_false), color = success)
                    false -> Text(stringResource(R.string.nickname_dup_true), color = errorLight)
                    null -> {}
                }

                // 성별
                Text("성별", style = Typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { gender = context.getString(R.string.male_kr) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (gender == context.getString(R.string.male_kr)) primaryLight else Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.male_kr), color = Color.White)
                    }
                    Button(
                        onClick = { gender = context.getString(R.string.female_kr) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (gender == context.getString(R.string.female_kr)) primaryLight else Color.LightGray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.female_kr), color = Color.White)
                    }
                }

                // 연월일 드롭다운 메뉴
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.birthday), style = Typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownMenuBox(
                            label = stringResource(R.string.year),
                            items = years,
                            selectedItem = selectedYear,
                            onItemSelected = { selectedYear = it }
                        )
                        DropdownMenuBox(
                            label = stringResource(R.string.month),
                            items = months,
                            selectedItem = selectedMonth,
                            onItemSelected = { selectedMonth = it }
                        )
                        DropdownMenuBox(
                            label = stringResource(R.string.day),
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
                    Text(stringResource(R.string.mbti), style = Typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownMenuBox(
                            label = stringResource(R.string.select),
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