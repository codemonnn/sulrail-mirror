package com.codemon.sulrail.presentation.ui.screen.place

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import android.widget.Toast
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.InputCard
import kotlinx.coroutines.launch

@Composable
fun PersonalPlaceScreen(
    scheduleId: Long = 0L,
    date: String = "",
    dayIndex: Int = 0,
    onNavigateBack: () -> Unit,
    onCustomPlanCreated: () -> Unit = {},
    viewModel: PersonalPlaceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    LaunchedEffect(scheduleId, date, dayIndex) {
        viewModel.setScheduleInfo(scheduleId, date, dayIndex)
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            // Toast 사용으로 즉시 표시하고 navigation 지연 없음
            Toast.makeText(context, "나만의 장소가 추가되었습니다.", Toast.LENGTH_SHORT).show()
            onCustomPlanCreated()
            viewModel.resetSuccess()
        }
    }
    
    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = stringResource(R.string.add_personal_place),
                onNavigationClick = onNavigateBack,
                showNavigationIcon = true
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            InputCard(
                title = stringResource(R.string.place_name),
                content = uiState.placeName,
                onContentChange = viewModel::updatePlaceName,
                placeholder = stringResource(R.string.insert_place_name),
                errorMessage = uiState.placeNameError?.let { stringResource(it) },
                modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
            )

            InputCard(
                title = stringResource(R.string.address),
                content = uiState.address,
                onContentChange = viewModel::updateAddress,
                placeholder = stringResource(R.string.insert_address),
                errorMessage = uiState.addressError?.let { stringResource(it) },
                modifier = Modifier.padding(bottom = 12.dp)
            )

            InputCard(
                title = stringResource(R.string.description),
                content = uiState.description,
                onContentChange = viewModel::updateDescription,
                placeholder = stringResource(R.string.insert_description),
                isRequired = false,
                maxLines = 6,
                supportingText = "${uiState.description.length}/100",
                modifier = Modifier.padding(bottom = 32.dp)
            )
            
            Button(
                onClick = viewModel::createCustomPlan,
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.onSurface,
                    disabledContentColor = MaterialTheme.colorScheme.onSurface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.add),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PersonalPlaceScreenPreview() {
    SulrailTheme {
        PersonalPlaceScreen(
            onNavigateBack = {}
        )
    }
}