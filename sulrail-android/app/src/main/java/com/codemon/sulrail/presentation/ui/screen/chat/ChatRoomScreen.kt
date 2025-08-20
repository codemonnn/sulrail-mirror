package com.codemon.sulrail.presentation.ui.screen.chat

import com.bumptech.glide.integration.compose.GlideImage
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.codemon.sulrail.R
import com.codemon.sulrail.domain.entity.chat.ChatMessage
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarWithOneAction
import com.codemon.sulrail.presentation.ui.component.NormalModal
import com.codemon.sulrail.presentation.ui.component.RenameChatTitleModal
import com.codemon.sulrail.presentation.viewmodel.UserDataViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.viewModelScope
import com.bumptech.glide.integration.compose.placeholder
import com.codemon.sulrail.presentation.theme.*
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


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
    var showRenameDialog by remember { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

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

    LaunchedEffect(accessToken) {
        val token = accessToken ?: return@LaunchedEffect
        socketViewModel.connectSocket(
            token = token,
            onConnected = { /* Log */ },
            onError = { e -> Log.e("STOMP", "connect error: ${e.message}", e) }
        )
    }

    DisposableEffect(viewModel.chatRoomId) {
        socketViewModel.subscribeToChatRoom(viewModel.chatRoomId) { msg ->
            viewModel.addSocketMessage(msg)
        }
        onDispose {
            socketViewModel.unsubscribe(viewModel.chatRoomId)
        }
    }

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

    // 초기 1회만 바닥으로
    LaunchedEffect(allItems.size, uiState.isLoading) {
        if (!didScrollToBottom && !uiState.isLoading && allItems.isNotEmpty()) {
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
                    // prepend 시작 직전 위치 캡처 (index/offset)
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
                val targetIndex = (anchorIndex + added).coerceAtMost(allItems.lastIndex)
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
            hasAcceptedCompanion=${uiState.hasAccepted}
            hasAddedToPlan=${uiState.hasScheduled}
            hasReviewedCompanion=${uiState.hasReviewed}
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
            onRenameClick = {
                showBottomSheet = false
                showRenameDialog = true
            },
            onLeaveClick = {
                showBottomSheet = false
                showLeaveDialog = true
            },
            isMate = (uiState.type?.equals("MATE", ignoreCase = true) == true),
            canLeave = !uiState.isHost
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

    if (uiState.type == "MATE" && showRenameDialog) {
        RenameChatTitleModal(
            currentTitle = uiState.title,
            isLoading = uiState.isRenaming,
            onDismiss = { if (!uiState.isRenaming) showRenameDialog = false },
            onConfirm = { input ->
                viewModel.renameTitle(input)
            }
        )
    }


    if (showLeaveDialog) {
        NormalModal(
            title = "채팅방 나가기",
            message = "정말로 채팅방을 나가시겠습니까?",
            onDismiss = { if (!uiState.isLeaving) showLeaveDialog = false },
            onConfirm = {
                if (!uiState.isLeaving) {
                    viewModel.leaveChatRoom()
                }
            }
        )
    }

    // 나가기
    LaunchedEffect(Unit) {
        viewModel.event.collect { event ->
            when (event) {
                is ChatRoomViewModel.UiEvent.LeaveSuccess -> {
                    socketViewModel.unsubscribe(viewModel.chatRoomId)
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.apply {
                            set("refresh_chat_lobby", true)
                            set("zero_room_id", viewModel.chatRoomId)
                        }

                    navController.popBackStack()
                    snackbarHostState.showSnackbar("채팅방에서 나갔습니다.")
                }
                is ChatRoomViewModel.UiEvent.ShowToast -> {
                    // TODO: Snackbar/Toast 표시
                }
                is ChatRoomViewModel.UiEvent.RenameSuccess -> {
                    showRenameDialog = false
                    showBottomSheet = false
                    snackbarHostState.showSnackbar("채팅방 이름이 변경되었습니다.")
                }
            }
        }
    }

    // 취소 버튼 동작
    BackHandler {
        // 모달이 열려 있으면 모달부터 닫기
        if (showRenameDialog) {
            showRenameDialog = false;return@BackHandler
        }
        // 바텀시트가 열려 있으면 시트부터 닫기
        if (showBottomSheet) {
            showBottomSheet = false; return@BackHandler
        }

        socketViewModel.unsubscribe(viewModel.chatRoomId)

        viewModel.viewModelScope.launch {
            kotlinx.coroutines.delay(150)
            navController.previousBackStackEntry?.savedStateHandle?.apply {
                set("refresh_chat_lobby", true)
                set("zero_room_id", viewModel.chatRoomId)
            }
            navController.popBackStack()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column ( modifier = Modifier.shadow(elevation = 2.dp) ) {
                CenterAlignedAppBarWithOneAction(
                    title = uiState.title?.ifBlank { null } ?: "채팅방",
                    onNavigationClick = {
                        socketViewModel.unsubscribe(viewModel.chatRoomId)
                        viewModel.viewModelScope.launch {
                            kotlinx.coroutines.delay(150)
                            navController.previousBackStackEntry?.savedStateHandle?.apply {
                                set("refresh_chat_lobby", true)
                                set("zero_room_id", viewModel.chatRoomId)
                            }
                            navController.popBackStack()
                        }
                    },
                    actionIcon = R.drawable.ic_menu_fill,
                    onActionClick = { showBottomSheet = true },
                    actionContentDescription = "메뉴"
                )

                Row(
                    modifier = Modifier
                        .clickable {
                            val mateRecruitmentId = uiState.mateRecruitmentId
                            if (mateRecruitmentId != null) {
                                navController.navigate("mate_detail/$mateRecruitmentId")

                            } else {
                                // id가 없을 때의 안전 처리 (선택)
                                Log.w("ChatRoom", "mateRecruitmentId is null: 동행 계획 화면으로 이동 불가")
                                // 스낵바를 사용하신다면 여기서 노출
                            }
                        }
                        .height(72.dp)
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 동행 계획 사진
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!uiState.imageUrl.isNullOrBlank()) {
                            GlideImage(
                                model = uiState.imageUrl,
                                contentDescription = "동행 계획 사진",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                loading = placeholder(R.drawable.logo),
                                failure = placeholder(R.drawable.logo)
                            )
                        }  else {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_person_fill),
                                contentDescription = "채팅방 사진 없음",
                                tint = Color.LightGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    val dateFmt = DateTimeFormatter.ofPattern("yy.MM.dd")
                    val dateLine = remember(uiState.planStartDate, uiState.planEndDate) {
                        val s = uiState.planStartDate?.format(dateFmt)
                        val e = uiState.planEndDate?.format(dateFmt)
                        if (s != null && e != null) "$s ~ $e" else null
                    }

                    // 동행 계획 제목, 날짜
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = uiState.recruitTitle?.ifBlank { null } ?: "동행 정보",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        if (dateLine != null) {
                            Text(
                                text = dateLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // 버튼 분기
                    val today = LocalDate.now()
                    val isMate = uiState.type == "MATE"
                    val isApply = uiState.type == "APPLY"

                    val showAccept  = isApply && uiState.isHost && (uiState.hasAccepted == false)
                    val showAddPlan = isMate  && (uiState.planStartDate?.let { today.isBefore(it) } == true) && (uiState.hasScheduled == false)
                    val showReview  = isMate  && (uiState.planStartDate?.let { !today.isBefore(it) } == true) && (uiState.hasReviewed == false)
                    val buttonLabel: String? = when {
                        showAccept  -> "동행 수락"
                        showAddPlan -> "내 계획에 추가"
                        showReview  -> "동행인 리뷰하기"
                        else        -> null
                    }

                    val otherId = remember(uiState.participants, currentUserId, uiState.type) {
                        if (uiState.type == "APPLY" && currentUserId != null) {
                            uiState.participants.keys.firstOrNull { it != currentUserId }
                            } else null
                    }
                    if (buttonLabel != null) {
                        TextButton(
                            onClick = {
                                when (buttonLabel) {
                                    "동행 수락" -> {
                                        val id = otherId
                                        if (id != null) viewModel.acceptCompanion(id)
                                        else Log.w("ChatRoom", "상대 사용자 ID를 찾을 수 없습니다.")
                                    }
                                    "내 계획에 추가" -> {
                                        val mateRecruitmentId = uiState.mateRecruitmentId
                                        if (mateRecruitmentId != null) {
                                            navController.navigate("chat_schedule_select/$mateRecruitmentId")
                                        }
                                    }
                                    "동행인 리뷰하기" -> {
                                        val mateRecruitmentId = uiState.mateRecruitmentId
                                        if (mateRecruitmentId != null) {
                                            navController.navigate("mate_review/$mateRecruitmentId")
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = buttonLabel,
                                color = tertiaryLight
                            )
                        }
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
                IconButton(onClick = { /* TODO: 추가 버튼 */ }) {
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
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
        ) {
            if (uiState.isPaging) {
                item(key = "top-loading") { TopPagingIndicator() }
            }

            itemsIndexed(
                items = allItems,
                key = { index, item ->
                    when (item) {
                        is String -> item
                        is ChatMessage -> item.id?.let { "msg_$it" } ?: "msg_${item.sentAt}_${item.senderId}"
                        else -> item.hashCode()
                    }
                }
            ) { index, item ->
                val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm") }
                fun minuteTextOf(msg: ChatMessage) = msg.sentAt.format(timeFmt)

                // 프로필, 채팅 시간 표시
                when (item) {
                    is String -> DateSeparator(item.removePrefix("DATE:"))
                    is ChatMessage -> {
                        val isMe = currentUserId?.let { id -> item.senderId == id } ?: false
                        val prev = allItems.getOrNull(index - 1)
                        val next = allItems.getOrNull(index + 1)

                        val prevChat = (prev as? ChatMessage)?.takeIf { it.messageType == "CHAT" }
                        val nextChat = (next as? ChatMessage)?.takeIf { it.messageType == "CHAT" }

                        // 프로필: 직전 메시지가 같은 사람이고 같은 HH:mm이면 숨김
                        val showProfile = !(prevChat is ChatMessage
                                && prevChat.senderId == item.senderId
                                && minuteTextOf(prevChat) == minuteTextOf(item))

                        // 시간: 다음 메시지가 같은 사람이고 같은 HH:mm이면 숨김
                        val showTime = !(nextChat is ChatMessage
                                && nextChat.senderId == item.senderId
                                && minuteTextOf(nextChat) == minuteTextOf(item))

                        when (item.messageType) {
                            "CHAT" -> ChatBubble(
                                text = item.content.orEmpty(),
                                isMe = isMe,
                                showProfile = showProfile,
                                timeText = if (showTime) minuteTextOf(item) else null,
                                profileUrl = if (isMe) null else uiState.participants[item.senderId]?.profile,
                                nickname = if (isMe) null else uiState.participants[item.senderId]?.nickname,
                                onProfileClick = {
                                    if (!isMe) {
                                        navController.navigate("profile_detail/${item.senderId}")
                                    }
                                }
                            )
                            "JOIN" -> {
                                val name = uiState.participants[item.senderId]?.nickname ?: item.senderId.toString()
                                SystemMessage("$name 님이 입장하셨습니다")
                            }
                            "LEAVE" -> {
                                val name = uiState.participants[item.senderId]?.nickname ?: item.senderId.toString()
                                SystemMessage("$name 님이 퇴장하셨습니다")
                            }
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
    onRenameClick: () -> Unit,
    onLeaveClick: () -> Unit,
    isMate: Boolean,
    canLeave: Boolean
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
                    HorizontalDivider(thickness = 1.dp, color = surfaceContainerHighLight)
                    SheetItem(text = "차단하기", icon = Icons.Default.Block, onClick = onBlockClick)
                    HorizontalDivider(thickness = 1.dp, color = surfaceContainerHighLight)
                    SheetItem(text = "알림 끄기", icon = Icons.Default.NotificationsOff, onClick = onMuteClick)
                    HorizontalDivider(thickness = 1.dp, color = surfaceContainerHighLight)
                    if (isMate) {
                        SheetItem(text = "채팅방 이름 변경", icon = Icons.Default.Edit, onClick = onRenameClick)
                        HorizontalDivider(thickness = 1.dp, color = surfaceContainerHighLight)
                    }
                    SheetItem(
                        text = "채팅방 나가기",
                        icon = Icons.Default.Delete,
                        textColor = errorLight,
                        onClick = onLeaveClick,
                        enabled = canLeave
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
    centerAlign: Boolean = false,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick, enabled = enabled)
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
                tint = if (enabled) textColor else Color.LightGray
            )
        }
        Text(
            text = text,
            color = if (enabled) textColor else Color.LightGray,
            fontSize = 16.sp,
            textAlign = if (centerAlign) TextAlign.Center else TextAlign.Start
        )
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ChatBubble(
    text: String,
    isMe: Boolean,
    showProfile: Boolean = true,
    timeText: String? = null,
    profileUrl: String?,
    nickname: String? = null,
    onProfileClick: () -> Unit = {}
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isMe && showProfile) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(52.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    if (!profileUrl.isNullOrBlank()) {
                        GlideImage(
                            model = profileUrl,
                            contentDescription = "채팅방 사진",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = placeholder(R.drawable.logo),
                            failure = placeholder(R.drawable.logo)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "프로필 없음",
                            tint = Color.LightGray
                        )
                    }
                }
                if (!nickname.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = nickname,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
        } else if (!isMe) {
            Spacer(modifier = Modifier.width(64.dp))
        }

        Row (verticalAlignment = Alignment.Bottom) {
            if (isMe) {
                // 내 채팅이라면 좌하단에 시간 표시
                if (!timeText.isNullOrEmpty()) {
                    Text(
                        text = timeText,
                        fontSize = 10.sp,
                        color = outlineDark
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Surface(
                    modifier = Modifier.widthIn(max = screenWidth * 0.7f),
                    color = secondaryLight,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = text,
                        modifier = Modifier.padding(10.dp),
                        color = Color.White
                    )
                }
            } else {
                // 상대 채팅이라면 우하단에 시간 표시
                Surface(
                    modifier = Modifier.widthIn(max = screenWidth * 0.6f),
                    color = surfaceContainerLight,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = text,
                        modifier = Modifier.padding(10.dp),
                        color = Color.Black
                    )
                }
                if (!timeText.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timeText,
                        fontSize = 10.sp,
                        color = outlineDark
                    )
                }
            }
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
                color = surfaceContainerLowLight,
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
            color = surfaceContainerLight,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = text,
                fontSize = 12.sp,
                color = outlineLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
