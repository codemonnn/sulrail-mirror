package com.codemon.sulrail.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import android.util.Log
import com.codemon.sulrail.presentation.theme.SulrailTheme

@Composable
fun InputCard(
    title: String? = null,
    content: String,
    onContentChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    isRequired: Boolean = true,
    errorMessage: String? = null,
    maxLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    supportingText: String? = null,
    onClick: (() -> Unit)? = null,
    readOnly: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        if(title != null){
            Text(
                text = if (isRequired) "$title *" else title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        
        // 클릭 이벤트 처리를 위한 InteractionSource
        val interactionSource = remember { MutableInteractionSource() }
        
        // 클릭 상태 감지
        if (onClick != null) {
            val isPressed by interactionSource.collectIsPressedAsState()
            LaunchedEffect(isPressed) {
                if (isPressed) {
                    Log.d("InputCard", "TextField clicked!")
                    onClick()
                }
            }
        }
        
        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            isError = errorMessage != null,
            maxLines = maxLines,
            readOnly = readOnly,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            interactionSource = interactionSource,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = if (maxLines > 1) 144.dp else 48.dp)
        )
        
        supportingText?.let { supportText ->
            Text(
                text = supportText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        
        errorMessage?.let { error ->
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InputCardPreview() {
    SulrailTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
        ) {
            InputCard(
                title = "주소",
                content = "",
                onContentChange = {},
                placeholder = "주소를 입력해주세요",
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            InputCard(
                title = "장소명",
                content = "카페 예시",
                onContentChange = {},
                placeholder = "장소명을 입력해주세요",
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            InputCard(
                title = "설명",
                content = "",
                onContentChange = {},
                placeholder = "설명을 입력해주세요 (선택사항)",
                isRequired = false,
                maxLines = 3,
                errorMessage = "오류 메시지 예시"
            )
        }
    }
}