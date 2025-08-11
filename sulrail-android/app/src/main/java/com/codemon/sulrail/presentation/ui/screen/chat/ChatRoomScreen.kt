package com.codemon.sulrail.presentation.ui.screen.chat

import com.bumptech.glide.integration.compose.GlideImage
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.clip
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarWithTwoActions
import com.codemon.sulrail.presentation.ui.component.NormalModal
import com.codemon.sulrail.presentation.viewmodel.UserDataViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
@Composable
fun ChatRoomScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: ChatRoomViewModel = hiltViewModel(),
    socketViewModel: ChatSocketViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    var showBottomSheet by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var showMuteDialog by remember { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf(false) }

    var message by remember { mutableStateOf("") }

    val userDataViewModel: UserDataViewModel = hiltViewModel()
    var currentUserId by remember { mutableStateOf<Long?>(null) }

    val listState = rememberLazyListState()

    val chatAsc = remember(uiState.messages) {
        uiState.messages.sortedBy { it.sentAt }
    }

    val allItems = remember(chatAsc) {
        chatAsc
            .groupBy { it.sentAt.toLocalDate() }
            .flatMap { (date, messages) ->
                listOf("DATE:$date") + messages
            }
    }

    val accessToken by userDataViewModel.userDataManager
        .getKey()
        .collectAsState(initial = null)

    LaunchedEffect(accessToken, viewModel.chatRoomId) {
        val token = accessToken ?: return@LaunchedEffect

        socketViewModel.connectSocket(
            token = token,
            onConnected = {
                // 방 구독 후, 수신된 메시지를 ViewModel 상태에 반영
                socketViewModel.subscribeToChatRoom(viewModel.chatRoomId) { msg ->
                    viewModel.addSocketMessage(msg)
                }
            },
            onError = { e ->
                Log.e("STOMP", "connect error: ${e.message}", e)
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose { socketViewModel.disconnectSocket() }
    }

    // ============ prepend 안정화용 상태 (index 기반) ============
    var isPrepending by remember { mutableStateOf(false) }
    var anchorIndex by remember { mutableStateOf(0) }
    var anchorOffset by remember { mutableStateOf(0) }
    var beforeSizeWhenPrepend by remember { mutableStateOf(0) }

    // 처음 한 번만 바닥으로 보내기 위한 플래그
    var didScrollToBottom by remember { mutableStateOf(false) }

    // "내가 보낸 직후" 다음 추가분에 대해 자동 스크롤할지 여부
    var shouldAutoScrollNext by remember { mutableStateOf(false) }

    // 지금 뷰가 '하단에 가까운지' 판정 (여유 1개 아이템)
    val isAtBottom by remember(listState) {
        derivedStateOf {
            val layout = listState.layoutInfo
            if (layout.totalItemsCount == 0) true else {
                val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
                val lastIndex = layout.totalItemsCount - 1
                lastVisible >= lastIndex - 1
            }
        }
    }

    LaunchedEffect(Unit) {
        currentUserId = userDataViewModel.userDataManager.getMemberId()
    }

    // 초기 1회만 바닥으로 (즉시 → 선언적 요청으로 교체)
    LaunchedEffect(allItems.size, uiState.isLoading) {
        if (!didScrollToBottom && !uiState.isLoading && allItems.isNotEmpty()) {
            // 🔁 scrollToItem -> requestScrollToItem (블로그 권장)
            listState.requestScrollToItem(allItems.lastIndex)
            didScrollToBottom = true
            return@LaunchedEffect
        }
    }

    // 새 아이템이 붙을 때(소켓/전송 반영) 조건부로 바닥 이동
    LaunchedEffect(allItems.size) {
        if (allItems.isNotEmpty()) {
            // 프리펜드 중에는 하단 자동 스크롤 금지
            Log.d(
                "ChatDebug",
                "isPrepending=$isPrepending, shouldAutoScrollNext=$shouldAutoScrollNext, isAtBottom=$isAtBottom"
            )
            if (!isPrepending && (shouldAutoScrollNext || isAtBottom)) {
                listState.animateScrollToItem(allItems.lastIndex)
            }
            shouldAutoScrollNext = false
        }
    }

    // 최상단 근접 감지: 프리펜드 직전 위치 저장
    LaunchedEffect(listState, uiState.isPaging, uiState.hasNext) {
        snapshotFlow {
            val first = listState.firstVisibleItemIndex
            val offset = listState.firstVisibleItemScrollOffset
            first == 0 && offset <= 10
        }
            .distinctUntilChanged()
            .collectLatest { atTop ->
                if (atTop && !uiState.isPaging && uiState.hasNext) {
                    // ✅ prepend 시작 직전 위치 캡처 (index/offset)
                    anchorIndex = listState.firstVisibleItemIndex
                    anchorOffset = listState.firstVisibleItemScrollOffset
                    beforeSizeWhenPrepend = allItems.size
                    isPrepending = true

                    viewModel.loadMoreOlder(viewModel.chatRoomId)
                }
            }
    }

    // 프리펜드 완료 후, 다음 프레임에 index 보정 + requestScrollToItem로 복원
    LaunchedEffect(uiState.isPaging, allItems.size) {
        val pagingDone = !uiState.isPaging && isPrepending
        if (pagingDone) {
            val added = (allItems.size - beforeSizeWhenPrepend).coerceAtLeast(0)
            if (added > 0) {
                // 👉 레이아웃이 한 프레임 반영된 뒤에 복원 (타이밍 핵심)
                withFrameNanos { /* wait one frame */ }
                val targetIndex = (anchorIndex + added).coerceAtMost(allItems.lastIndex)
                // 👉 즉시가 아니라 선언적 요청으로 위치 고정
                listState.requestScrollToItem(targetIndex, anchorOffset)
            }
            isPrepending = false
            beforeSizeWhenPrepend = 0
            anchorIndex = 0
            anchorOffset = 0
        }
    }

    LaunchedEffect(uiState) {
        Log.d(
            "TopBarCheck",
            """
        participants=${uiState.participants.size}
        isHost=${uiState.isHost}
        hasAcceptedCompanion=${uiState.hasAcceptedCompanion}
        hasAddedToPlan=${uiState.hasAddedToPlan}
        hasReviewedCompanion=${uiState.hasReviewedCompanion}
        planStartDate=${uiState.planStartDate}
        today=${LocalDate.now()}
        """.trimIndent()
        )
    }

    if (showBottomSheet) {
        ChatRoomBottomSheet(
            onDismiss = { showBottomSheet = false },
            onReportClick = { showReportDialog = true },
            onBlockClick = { showBlockDialog = true },
            onMuteClick = { showMuteDialog = true },
            onLeaveClick = { showLeaveDialog = true }
        )
    }

    if (showReportDialog) {
        NormalModal(
            title = "신고하기",
            message = "상대방을 신고할까요?",
            onDismiss = { showReportDialog = false },
            onConfirm = { /* TODO: 신고 구현 */ }
        )
    }

    if (showBlockDialog) {
        NormalModal(
            title = "차단하기",
            message = "상대방을 차단할까요?",
            onDismiss = { showBlockDialog = false },
            onConfirm = { /* TODO: 차단 구현 */ }
        )
    }

    if (showMuteDialog) {
        NormalModal(
            title = "채팅방 알림 끄기",
            message = "채팅방 알림을 끌까요?",
            onDismiss = { showMuteDialog = false },
            onConfirm = { /* TODO: 알림 끄기 구현 */ }
        )
    }

    if (showLeaveDialog) {
        NormalModal(
            title = "채팅방 나가기",
            message = "정말로 채팅방을 나가시겠습니까?",
            onDismiss = { showLeaveDialog = false },
            onConfirm = { /* TODO: 나가기 구현 */ }
        )
    }

    Scaffold(
        topBar = {
            Column {
                CenterAlignedAppBarWithTwoActions(
                    title = uiState.title?.ifBlank { null } ?: "채팅방",
                    onNavigationClick = { navController.popBackStack() },
                    firstActionIcon = R.drawable.ic_search_fill,
                    onFirstActionClick = { /* TODO */ },
                    firstActionContentDescription = "검색",
                    secondActionIcon = R.drawable.ic_menu_fill,
                    onSecondActionClick = { showBottomSheet = true },
                    secondActionContentDescription = "메뉴"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.imageUrl.isNullOrBlank()) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "기본 이미지",
                            tint = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        )
                    } else {
                        GlideImage(
                            model = uiState.imageUrl,
                            contentDescription = "채팅방 사진",
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    val dateFmt = DateTimeFormatter.ISO_DATE
                    val dateLine = remember(uiState.planStartDate, uiState.planEndDate) {
                        val s = uiState.planStartDate?.format(dateFmt)
                        val e = uiState.planEndDate?.format(dateFmt)
                        if (s != null && e != null) "$s ~ $e" else null
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.title?.ifBlank { null } ?: "채팅방",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (dateLine != null) {
                            Text(
                                text = dateLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    val participantsCount = uiState.participants.size
                    val isGroupChat = participantsCount >= 3
                    val today = LocalDate.now()

                    val buttonLabel: String? = when {
                        !isGroupChat && uiState.isHost && !uiState.hasAcceptedCompanion -> "동행 수락"
                        isGroupChat && (uiState.planStartDate?.let { today.isBefore(it) } == true) && !uiState.hasAddedToPlan -> "내 계획에 추가하기"
                        isGroupChat && (uiState.planStartDate?.let { !today.isBefore(it) } == true) && !uiState.hasReviewedCompanion -> "동행인 리뷰하기"
                        else -> null
                    }

                    if (buttonLabel != null) {
                        Button(
                            onClick = {
                                when (buttonLabel) {
                                    "동행 수락" -> viewModel.acceptCompanion()
                                    "내 계획에 추가하기" -> viewModel.addRoomPlanToMyPlan()
                                    "동행인 리뷰하기" -> viewModel.markReviewedCompanion()
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) { Text(buttonLabel) }
                    }
                }
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* TODO */ }) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "추가")
                }

                CustomTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = {
                    if (message.isNotBlank()) {
                        shouldAutoScrollNext = true
                        socketViewModel.sendMessage(viewModel.chatRoomId, message.trim())
                        message = ""
                    }
                }) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_send_unfill),
                        contentDescription = "전송")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .background(Color.White)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxSize(),
        ) {
            if (uiState.isPaging) {
                item(key = "top-loading") { TopPagingIndicator() }
            }

            items(
                items = allItems,
                key = { item ->
                    when (item) {
                        is String -> item
                        is ChatMessage -> item.id?.let { "msg_$it" } ?: "msg_${item.sentAt}_${item.senderId}"
                        else -> item.hashCode()
                    }
                }
            ) { item ->
                when (item) {
                    is String -> DateSeparator(item.removePrefix("DATE:"))
                    is ChatMessage -> {
                        val isMe = currentUserId?.let { id -> item.senderId == id } ?: false
                        when (item.messageType) {
                            "CHAT" -> ChatBubble(item.content.orEmpty(), isMe = isMe)
                            "JOIN" -> SystemMessage("${item.senderId}님이 입장하셨습니다")
                            "LEAVE" -> SystemMessage("${item.senderId}님이 퇴장하셨습니다")
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatRoomBottomSheet(
    onDismiss: () -> Unit,
    onReportClick: () -> Unit,
    onBlockClick: () -> Unit,
    onMuteClick: () -> Unit,
    onLeaveClick: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SheetItem(text = "신고하기", icon = Icons.Default.Warning, onClick = onReportClick,)
                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFEAEAEA))
                    SheetItem(text = "차단하기", icon = Icons.Default.Block, onClick = onBlockClick)
                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFEAEAEA))
                    SheetItem(text = "알림 끄기", icon = Icons.Default.NotificationsOff, onClick = onMuteClick)
                    HorizontalDivider(thickness = 1.dp, color = Color(0xFFEAEAEA))
                    SheetItem(
                        text = "채팅방 나가기",
                        icon = Icons.Default.Delete,
                        textColor = Color(0xFFE53935),
                        onClick = onLeaveClick
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDismiss)
            ) {
                SheetItem(
                    text = "취소",
                    onClick = onDismiss,
                    textColor = Color.Gray,
                    centerAlign = true
                )
            }
        }
    }
}

@Composable
private fun TopPagingIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun SheetItem(
    text: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    textColor: Color = Color.Black,
    centerAlign: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = if (centerAlign) 0.dp else 20.dp,
                top = 12.dp,
                bottom = 12.dp
            ),
        horizontalArrangement = if (centerAlign) Arrangement.Center else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.padding(end = 12.dp),
                tint = textColor
            )
        }
        Text(
            text = text,
            color = textColor,
            fontSize = 16.sp,
            textAlign = if (centerAlign) TextAlign.Center else TextAlign.Start
        )
    }
}

@Composable
fun ChatBubble(text: String, isMe: Boolean) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMe) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "프로필",
                modifier = Modifier
                    .size(32.dp)
                    .padding(end = 8.dp),
                tint = Color.Gray
            )
        }

        Surface(
            modifier = Modifier.widthIn(max = screenWidth * 0.7f),
            color = if (isMe) Color(0xFF4DA6B3) else Color(0xFFF1F1F1),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(10.dp),
                color = if (isMe) Color.White else Color.Black
            )
        }
    }
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
fun DateSeparator(date: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date,
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
fun CustomTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "메시지 보내기"
) {
    val scrollState = rememberScrollState()

    LaunchedEffect(value) { scrollState.scrollTo(scrollState.maxValue) }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = false,
        textStyle = TextStyle(fontSize = 14.sp, color = Color.Black),
        modifier = modifier
            .heightIn(min = 40.dp, max = 60.dp)
            .verticalScroll(scrollState)
            .background(
                color = Color(0xFFF5F5F5),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .fillMaxWidth(),
        decorationBox = { innerTextField ->
            if (value.isEmpty()) {
                Text(text = placeholder, fontSize = 14.sp, color = Color.Gray)
            }
            innerTextField()
        }
    )
}

@Composable
fun SystemMessage(text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Color(0xFFF2F2F2),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = text,
                fontSize = 12.sp,
                color = Color(0xFF888888),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
