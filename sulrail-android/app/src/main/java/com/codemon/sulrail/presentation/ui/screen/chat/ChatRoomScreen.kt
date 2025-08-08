package com.codemon.sulrail.presentation.ui.screen.chat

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarWithTwoActions
import com.codemon.sulrail.presentation.ui.component.NormalModal
import com.codemon.sulrail.presentation.viewmodel.UserDataViewModel
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime



@OptIn(ExperimentalMaterial3Api::class)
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

    var currentUserId by remember { mutableStateOf<Long?>(null) }
    val userDataViewModel: UserDataViewModel = hiltViewModel()

    val listState = rememberLazyListState()
    val allItems = remember(uiState.messages) {
        uiState.messages
            .groupBy { it.sentAt.toLocalDate() }
            .flatMap { (date, messages) ->
                listOf("DATE:$date") + messages
            }
    }

    LaunchedEffect(allItems.size) {
        if (allItems.isNotEmpty()) {
            listState.animateScrollToItem(index = allItems.lastIndex)
        }
    }

    LaunchedEffect(Unit) {
        currentUserId = userDataViewModel.userDataManager.getMemberId()
        Log.d("STOMP", "LaunchedEffect 진입")

        val token = userDataViewModel.userDataManager.getKey().first()
        Log.d("STOMP", "받은 토큰: $token")
        Log.d("STOMP", "chatRoomId: ${viewModel.chatRoomId}")

        if (token == null) {
            Log.e("TOKEN", "AccessToken이 없습니다. WebSocket 연결 생략")
            return@LaunchedEffect
        }

        socketViewModel.connectSocket(
            token = token,
            onConnected = {
                Log.d("STOMP", "WebSocket 연결 완료 → subscribeToChatRoom 호출")
                socketViewModel.subscribeToChatRoom(viewModel.chatRoomId) { socketMessage ->
                    viewModel.addSocketMessage(socketMessage)
                }
            }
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
            CenterAlignedAppBarWithTwoActions(
                title = "개인 채팅",
                onNavigationClick = {
                    navController.popBackStack()
                },
                firstActionIcon = R.drawable.ic_search_fill,
                onFirstActionClick = { /* TODO: 검색 기능 구현 */ },
                firstActionContentDescription = "검색",
                secondActionIcon = R.drawable.ic_menu_fill,
                onSecondActionClick = { showBottomSheet = true },
                secondActionContentDescription = "메뉴"
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 왼쪽 + 버튼
                IconButton(onClick = { /* TODO: 추가 기능 구현 */ }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "추가"
                    )
                }

                CustomTextField(
                    value = message,
                    onValueChange = { message = it },
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = {
                    if (message.isNotBlank()) {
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
            items(allItems) { item ->
                when (item) {
                    is String -> DateSeparator(item.removePrefix("DATE:"))
                    is ChatMessage -> {
                        val isMe = item.senderId == currentUserId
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
                modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss)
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

    LaunchedEffect(value) {
        scrollState.scrollTo(scrollState.maxValue)
    }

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
                Text(
                    text = placeholder,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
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
            color = Color(0xFFF2F2F2), // 연한 회색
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

@Preview(showBackground = true)
@Composable
fun FullChatRoomScreenPreview() {
    val fakeMessages = listOf(
        ChatMessage(1, "안녕하세요", LocalDateTime.parse("2025-07-21T09:00:00"), 1, "CHAT"),
        ChatMessage(2, "두둥근님", LocalDateTime.parse("2025-07-21T09:01:00"), 1, "CHAT"),
        ChatMessage(3, "네 안녕하세요", LocalDateTime.parse("2025-07-21T09:02:00"), 2, "CHAT"),
        ChatMessage(4, null, LocalDateTime.parse("2025-07-21T09:03:00"), 3, "JOIN"),
        ChatMessage(5, "언제 오세요?", LocalDateTime.parse("2025-07-22T09:00:00"), 1, "CHAT"),
        ChatMessage(6, null, LocalDateTime.parse("2025-07-22T09:05:00"), 3, "LEAVE")
    )

    val previewUiState = ChatRoomUiState(messages = fakeMessages)

    var message by remember { mutableStateOf("") }

    MaterialTheme {
        Scaffold(
            topBar = {
                CenterAlignedAppBarWithTwoActions(
                    title = "개인 채팅",
                    onNavigationClick = {},
                    firstActionIcon = R.drawable.ic_search_fill,
                    onFirstActionClick = {},
                    firstActionContentDescription = "검색",
                    secondActionIcon = R.drawable.ic_menu_fill,
                    onSecondActionClick = {},
                    secondActionContentDescription = "메뉴"
                )
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "추가"
                        )
                    }
                    CustomTextField(
                        value = message,
                        onValueChange = { message = it },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {}) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_send_unfill),
                            contentDescription = "전송"
                        )
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxSize(),
                reverseLayout = false
            ) {
                previewUiState.messages.groupBy { it.sentAt.toLocalDate() }.forEach { (date, messagesOnDate) ->
                    item {
                        DateSeparator(date.toString())
                    }
                    items(messagesOnDate) { message ->
                        val isMe = message.senderId == 1L
                        when (message.messageType) {
                            "CHAT" -> ChatBubble(message.content ?: "", isMe = isMe)
                            "JOIN" -> SystemMessage("${message.senderId}님이 입장하셨습니다")
                            "LEAVE" -> SystemMessage("${message.senderId}님이 퇴장하셨습니다")
                        }
                    }
                }
            }
        }
    }
}