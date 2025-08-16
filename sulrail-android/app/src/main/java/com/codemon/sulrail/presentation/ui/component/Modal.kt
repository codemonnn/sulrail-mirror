package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


@Composable
fun AlertModal(
    title: String,
    message: String,
    confirmText: String = "확인",
    cancelText: String = "취소",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmTextColor: Color = Color.Black,
    cancelTextColor: Color = Color.Red,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmText, color = confirmTextColor)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = cancelText, color = cancelTextColor)
            }
        }
    )
}

@Composable
fun NormalModal(
    title: String,
    message: String,
    confirmText: String = "확인",
    cancelText: String = "취소",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    confirmTextColor: Color = Color.Black,
    cancelTextColor: Color = Color.Red,
) {
    Dialog(onDismissRequest = onDismiss) {
        (LocalView.current.parent as DialogWindowProvider)?.window?.setDimAmount(0.2f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onDismiss() }
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(24.dp)
            ) {
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = message)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(text = cancelText, color = cancelTextColor)
                        }
                        TextButton(onClick = onConfirm) {
                            Text(text = confirmText, color = confirmTextColor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TextInputModal(
    title: String,
    initial: String = "",
    placeholder: String = "",
    confirmText: String = "확인",
    cancelText: String = "취소",
    isLoading: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    validate: (String) -> String? = { null }, // 유효하면 null, 에러 메시지 반환
) {
    var text by remember { mutableStateOf(initial) }
    val errorText = validate(text)
    val confirmEnabled = !isLoading && errorText == null && text.isNotBlank()

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text(text = title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { if (placeholder.isNotEmpty()) Text(placeholder) },
                enabled = !isLoading,
                isError = errorText != null,
                supportingText = { if (errorText != null) Text(errorText, color = MaterialTheme.colorScheme.error) }
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(text) },
                enabled = confirmEnabled
            ) {
                if (isLoading) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Text(text = confirmText, color = Color.Black)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { if (!isLoading) onDismiss() }, enabled = !isLoading) {
                Text(text = cancelText, color = Color.Red)
            }
        }
    )
}

/**
채팅방 제목 변경용 프리셋
 */
@Composable
fun RenameChatTitleModal(
    currentTitle: String?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    TextInputModal(
        title = "채팅방 이름 수정",
        initial = currentTitle.orEmpty(),
        placeholder = "새 이름을 입력하세요",
        confirmText = "변경",
        cancelText = "취소",
        isLoading = isLoading,
        onDismiss = onDismiss,
        onConfirm = { input -> onConfirm(input.trim()) },
        validate = { text ->
            when {
                text.isBlank() -> "빈 이름은 사용할 수 없습니다."
                text.length > 30 -> "30자 이내로 입력해 주세요."
                else -> null
            }
        }
    )
}



@Preview(name = "TextInputModal - 기본", showBackground = true)
@Composable
private fun Preview_TextInputModal_Default() {
    MaterialTheme {
        TextInputModal(
            title = "채팅방 이름 수정",
            initial = "순천 동행",
            placeholder = "새 이름을 입력하세요",
            confirmText = "변경",
            cancelText = "취소",
            isLoading = false,
            onDismiss = {},
            onConfirm = { /* no-op */ },
            validate = { text ->
                when {
                    text.isBlank() -> "빈 이름은 사용할 수 없습니다."
                    text.length > 30 -> "30자 이내로 입력해 주세요."
                    else -> null
                }
            }
        )
    }
}

@Preview(name = "RenameChatTitleModal - 기본", showBackground = true)
@Composable
private fun Preview_RenameChatTitleModal_Default() {
    MaterialTheme {
        RenameChatTitleModal(
            currentTitle = "순천 동행",
            isLoading = false,
            onDismiss = {},
            onConfirm = { /* no-op */ }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AlertModalPreview() {
    AlertModal(
        title = "제목입니다",
        message = "이것은 모달의 메시지입니다.",
        onDismiss = {},
        onConfirm = {}
    )
}

@Preview(showBackground = true)
@Composable
fun NormalModalPreview() {
    NormalModal(
        title = "제목입니다",
        message = "이것은 모달의 메시지입니다.",
        onDismiss = {},
        onConfirm = {}
    )
}
