package com.codemon.sulrail.presentation.ui.screen.place

import android.webkit.JavascriptInterface
import android.util.Log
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.viewinterop.AndroidView
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.SulrailTheme
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBar
import com.codemon.sulrail.presentation.ui.component.InputCard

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
    var showWebView by remember { mutableStateOf(false) } // WebView Flag 변수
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

    if (showWebView) {
        DaumPostcodeScreen(
            onAddressSelected = { address ->
                viewModel.updateAddress(address)
            },
            onClose = {
                showWebView = false 
            }
        )
    } else {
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
                    onContentChange = {},
                    placeholder = stringResource(R.string.insert_address),
                    errorMessage = uiState.addressError?.let { stringResource(it) },
                    readOnly = true,
                    onClick = {
                        showWebView = true 
                    }, // 클릭 시 WebView 띄우기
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
}

/**
 * 다음 우편번호 검색을 위한 WebView 컴포저블
 * 
 * @param onAddressSelected 주소가 선택되었을 때 호출되는 콜백 함수
 * @param onClose WebView를 닫을 때 호출되는 콜백 함수
 */
@Composable
fun DaumPostcodeScreen(
    onAddressSelected: (String) -> Unit,
    onClose: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedAppBar(
                title = "주소 검색",
                onNavigationClick = onClose,
                showNavigationIcon = true
            )
        }
    ) { paddingValues ->
        AndroidView(
            factory = { context ->
                android.webkit.WebView(context).apply {
                    // WebView 기본 설정
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        javaScriptCanOpenWindowsAutomatically = true
                        allowContentAccess = true
                        allowFileAccess = true
                        allowUniversalAccessFromFileURLs = true
                        allowFileAccessFromFileURLs = true
                        mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        setSupportMultipleWindows(true)
                        setSupportZoom(false)
                        builtInZoomControls = false
                        displayZoomControls = false
                        loadsImagesAutomatically = true
                        blockNetworkImage = false
                        blockNetworkLoads = false
                    }

                    // WebView 클라이언트 설정
                    webViewClient = object : android.webkit.WebViewClient() {
                        override fun onPageStarted(view: android.webkit.WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                        }
                        
                        override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                            super.onPageFinished(view, url)
                        }
                        
                        override fun onReceivedError(view: android.webkit.WebView?, request: android.webkit.WebResourceRequest?, error: android.webkit.WebResourceError?) {
                            super.onReceivedError(view, request, error)
                        }
                    }
                    
                    // WebChromeClient 설정 (JavaScript 콘솔 로그 및 팝업 처리)
                    webChromeClient = object : android.webkit.WebChromeClient() {
                        override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                            return true
                        }
                        
                        override fun onCreateWindow(
                            view: android.webkit.WebView?,
                            isDialog: Boolean,
                            isUserGesture: Boolean,
                            resultMsg: android.os.Message?
                        ): Boolean {
                            
                            // 새 WebView 생성하여 팝업 처리
                            val newWebView = android.webkit.WebView(context)
                            newWebView.settings.javaScriptEnabled = true
                            newWebView.settings.domStorageEnabled = true
                            newWebView.settings.javaScriptCanOpenWindowsAutomatically = true
                            newWebView.settings.setSupportMultipleWindows(true)
                            
                            newWebView.webViewClient = object : android.webkit.WebViewClient() {
                                override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                }
                            }
                            
                            newWebView.webChromeClient = object : android.webkit.WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                                    return true
                                }
                                
                                override fun onCloseWindow(window: android.webkit.WebView?) {
                                }
                            }
                            
                            // JavaScript 인터페이스를 팝업 WebView에도 추가
                            newWebView.addJavascriptInterface(object {
                                @JavascriptInterface
                                fun processDATA(address: String) {
                                    onAddressSelected(address)
                                    onClose()
                                }
                            }, "Android")
                            
                            val transport = resultMsg?.obj as? android.webkit.WebView.WebViewTransport
                            transport?.webView = newWebView
                            resultMsg?.sendToTarget()
                            
                            return true
                        }
                        
                        override fun onCloseWindow(window: android.webkit.WebView?) { }
                    }
                    
                    // JavaScript 인터페이스 추가
                    addJavascriptInterface(object {
                        @JavascriptInterface
                        fun processDATA(address: String) {
                            onAddressSelected(address)
                            onClose()
                        }
                    }, "Android")

                    // WebView 배경색 설정
                    setBackgroundColor(android.graphics.Color.WHITE)

                    // HTML 파일 로드
                    loadUrl("file:///android_asset/daum_postcode.html")
                }
            },
            update = { webView -> },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
        )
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