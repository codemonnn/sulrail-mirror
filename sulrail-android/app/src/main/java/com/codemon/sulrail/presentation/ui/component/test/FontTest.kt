package com.codemon.sulrail.presentation.ui.component.test

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FontTestScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SUITE 폰트 Typography 테스트",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        FontStyleCard(
            title = "Display Styles",
            styles = listOf(
                "displayLarge" to MaterialTheme.typography.displayLarge,
                "displayMedium" to MaterialTheme.typography.displayMedium,
                "displaySmall" to MaterialTheme.typography.displaySmall
            )
        )

        FontStyleCard(
            title = "Headline Styles",
            styles = listOf(
                "headlineLarge" to MaterialTheme.typography.headlineLarge,
                "headlineMedium" to MaterialTheme.typography.headlineMedium,
                "headlineSmall" to MaterialTheme.typography.headlineSmall
            )
        )

        FontStyleCard(
            title = "Title Styles",
            styles = listOf(
                "titleLarge" to MaterialTheme.typography.titleLarge,
                "titleMedium" to MaterialTheme.typography.titleMedium,
                "titleSmall" to MaterialTheme.typography.titleSmall
            )
        )

        FontStyleCard(
            title = "Body Styles",
            styles = listOf(
                "bodyLarge" to MaterialTheme.typography.bodyLarge,
                "bodyMedium" to MaterialTheme.typography.bodyMedium,
                "bodySmall" to MaterialTheme.typography.bodySmall
            )
        )

        FontStyleCard(
            title = "Label Styles",
            styles = listOf(
                "labelLarge" to MaterialTheme.typography.labelLarge,
                "labelMedium" to MaterialTheme.typography.labelMedium,
                "labelSmall" to MaterialTheme.typography.labelSmall
            )
        )

        FontWeightTestCard()
        
        // 하단 여백 추가
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(bottom = 32.dp))
    }
}

@Composable
private fun FontStyleCard(
    title: String,
    styles: List<Pair<String, androidx.compose.ui.text.TextStyle>>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            styles.forEach { (name, style) ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "설레일 SUITE 폰트 테스트",
                        style = style
                    )
                }
            }
        }
    }
}

@Composable
private fun FontWeightTestCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Font Weight Test",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            
            val weightTests = listOf(
                "Light" to androidx.compose.ui.text.font.FontWeight.Light,
                "Regular" to androidx.compose.ui.text.font.FontWeight.Normal,
                "Medium" to androidx.compose.ui.text.font.FontWeight.Medium,
                "SemiBold" to androidx.compose.ui.text.font.FontWeight.SemiBold,
                "Bold" to androidx.compose.ui.text.font.FontWeight.Bold,
                "ExtraBold" to androidx.compose.ui.text.font.FontWeight.ExtraBold,
                "Heavy" to androidx.compose.ui.text.font.FontWeight.Black
            )
            
            weightTests.forEach { (name, weight) ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$name (${weight.weight})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "설레일 SUITE $name 폰트",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = weight)
                    )
                }
            }
        }
    }
}