package com.codemon.sulrail.presentation.ui.screen.chat

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.crown
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarNoButtons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatLobbyScreen(
    navController: NavController,
    onNavigateToChatRoom: (Long) -> Unit,
    viewModel: ChatLobbyViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    // 새로고침 플래그
    val shouldRefresh by remember(navController) {
        navController.currentBackStackEntry!!
            .savedStateHandle
            .getStateFlow("refresh_chat_lobby", false)
    }.collectAsState()

    // “나온 방을 0으로 보정”할 대상 ID
    val zeroRoomId by remember(navController) {
        navController.currentBackStackEntry!!
            .savedStateHandle
            .getStateFlow("zero_room_id", -1L)
    }.collectAsState()

    // 로비 새로고침 → 끝난 뒤 해당 방만 0 보정 → 키 리셋
    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            viewModel.loadChatRooms()

            if (zeroRoomId > 0) {
                viewModel.setUnreadCount(zeroRoomId, 0)
                navController.currentBackStackEntry?.savedStateHandle?.set("zero_room_id", -1L)
            }

            navController.currentBackStackEntry?.savedStateHandle?.set("refresh_chat_lobby", false)
        }
    }

    val filteredList = when (uiState.selectedFilter) {
        ChatFilter.ALL -> uiState.chatList
        ChatFilter.PERSONAL -> uiState.chatList.filter { it.type == "APPLY" }
        ChatFilter.GROUP -> uiState.chatList.filter { it.type == "MATE" }
    }

    Scaffold(
        topBar = {
            CenterAlignedAppBarNoButtons(
                title = "채팅",
                showNavigationIcon = true
            )
        },
    ) { innerPadding ->

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .background(Color.White)
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(15.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = uiState.selectedFilter == ChatFilter.ALL,
                    onClick = { viewModel.selectFilter(ChatFilter.ALL) },
                    label = { Text("전체") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == ChatFilter.PERSONAL,
                    onClick = { viewModel.selectFilter(ChatFilter.PERSONAL) },
                    label = { Text("개인") }
                )
                FilterChip(
                    selected = uiState.selectedFilter == ChatFilter.GROUP,
                    onClick = { viewModel.selectFilter(ChatFilter.GROUP) },
                    label = { Text("동행") }
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredList) { item ->
                    ChatListItem(
                        chatItem = item,
                        onClick = {
                            viewModel.setUnreadCount(item.id, 0)
                            onNavigateToChatRoom(item.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ChatListItem(
    chatItem: ChatItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChatProfileBox(chatItem.images, chatItem.participantSize, chatItem.isHost)

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = chatItem.title?.ifBlank {null} ?: "채팅방",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 18.sp,
                    modifier = Modifier.widthIn(max = 240.dp)
                )
                if (chatItem.participantSize > 2) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${chatItem.participantSize}",
                        fontSize = 18.sp,
                        color = Color.Gray
                    )
                }
            }
            Text(
                text = chatItem.lastMessageContent,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 15.sp
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            if (chatItem.unreadCount > 0) {
                Badge {
                    Text(text = chatItem.unreadCount.toString())
                }
            }
            Text(
                text = chatItem.formattedTime(),
                fontSize = 12.sp
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ChatProfileBox(images: List<String>, participantSize: Int, isHost: Boolean) {
    // 참가 인원수 기준 최대 표출 개수(본인 제외 룰)
    val maxImages = when {
        participantSize <= 2 -> 1
        participantSize == 3 -> 2
        participantSize == 4 -> 3
        else -> 4
    }

    // 빈 문자열/중복 제거 후 개수 제한
    val displayImages = if (participantSize == 1) {
        listOf("drawable://" + R.drawable.ic_person_fill) // 기본 프로필
    } else {
        images.filter { it.isNotBlank() }.take(maxImages)
    }

    val size = when (displayImages.size) {
        1 -> 56.dp
        2 -> 40.dp
        3 -> 30.dp
        else -> 28.dp
    }

    Box(modifier = Modifier.size(56.dp)) {
        displayImages.getOrNull(0)?.let {
            Avatar(
                url = it,
                size = size,
                modifier = Modifier.align(if (displayImages.size == 1) Alignment.Center else Alignment.TopStart)
            )
        }
        displayImages.getOrNull(1)?.let {
            Avatar(
                url = it,
                size = size,
                modifier = Modifier.align(
                    when (displayImages.size) {
                        2 -> Alignment.BottomEnd
                        else -> Alignment.TopEnd
                    }
                )
            )
        }
        displayImages.getOrNull(2)?.let {
            Avatar(
                url = it,
                size = size,
                modifier = Modifier.align(if (displayImages.size == 3) Alignment.BottomCenter else Alignment.BottomStart)
            )
        }
        displayImages.getOrNull(3)?.let {
            Avatar(
                url = it,
                size = size,
                modifier = Modifier.align(Alignment.BottomEnd)
            )
        }

        if (isHost) {
            Icon(
                painter = painterResource(id = R.drawable.ic_crown_fill),
                contentDescription = "Group Leader",
                tint = crown,
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 2.dp, y = (-2).dp)
            )
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
private fun Avatar(
    url: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    @DrawableRes placeholderRes: Int = R.drawable.logo // 실제 존재하는 리소스 ID 사용
) {
    // http/https만 네트워크 로딩, 그 외는 로컬 리소스로 대체
    val model: Any = if (!url.isNullOrBlank() && (url.startsWith("http://") || url.startsWith("https://"))) {
        url
    } else {
        placeholderRes
    }

    val sizePx = with(LocalDensity.current) { size.roundToPx() }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color(0xFFF2F2F2))
    ) {
        GlideImage(
            model = model,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
            loading = placeholder(placeholderRes),
            failure = placeholder(placeholderRes),
            requestBuilderTransform = { rb ->
                rb
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .override(sizePx, sizePx) // 썸네일 크기로 디코딩 → 메모리/CPU 절약
                    .dontAnimate()            // 작은 썸네일 애니메이션 비용 제거
            }
        )
    }
}