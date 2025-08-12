package com.codemon.sulrail.presentation.ui.component

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

/**
 * 공통 에러 메시지 표시 컴포넌트
 * Toast를 통해 에러 메시지를 표시하고 자동으로 클리어 처리
 */
@Composable
fun ErrorMessage(
    errorMessage: String?,
    onErrorCleared: () -> Unit
) {
    val context = LocalContext.current
    
    errorMessage?.let { error ->
        LaunchedEffect(error) {
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            onErrorCleared()
        }
    }
}

/**
 * Toast 메시지 표시 컴포넌트
 * 일반적인 정보성 메시지 표시용
 */
@Composable
fun ToastMessage(
    message: String?,
    onMessageCleared: () -> Unit
) {
    val context = LocalContext.current
    
    message?.let { msg ->
        LaunchedEffect(msg) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onMessageCleared()
        }
    }
}