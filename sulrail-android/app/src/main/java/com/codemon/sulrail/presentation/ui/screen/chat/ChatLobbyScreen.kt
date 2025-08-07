package com.codemon.sulrail.presentation.ui.screen.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.crown
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarNoButtons
import com.codemon.sulrail.presentation.ui.component.SulrailBottomNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatLobbyScreen(
    onNavigateToChatRoom: (Long) -> Unit,
    viewModel: ChatLobbyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadChatRooms()
    }

    val totalUnreadCount = uiState.chatList.sumOf { it.unreadCount }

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
        ChatProfileBox(chatItem.images, chatItem.isHost)

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = chatItem.title,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 18.sp,
                    modifier = Modifier.widthIn(max = 240.dp)
                )
                if (chatItem.participantSize > 1) {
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

@Composable
fun ChatProfileBox(images: List<String>, isHost: Boolean) {
    val size = when (images.size) {
        1 -> 56.dp
        2 -> 40.dp
        3 -> 30.dp
        else -> 28.dp
    }

    Box(modifier = Modifier.size(56.dp)) {
        images.getOrNull(0)?.let {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = getTintColor(it),
                modifier = Modifier
                    .size(size)
                    .align(
                        when (images.size) {
                            1 -> Alignment.Center
                            else -> Alignment.TopStart
                        }
                    )
            )
        }

        images.getOrNull(1)?.let {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = getTintColor(it),
                modifier = Modifier
                    .size(size)
                    .align(
                        when (images.size) {
                            2 -> Alignment.BottomEnd
                            3 -> Alignment.TopEnd
                            else -> Alignment.TopEnd
                        }
                    )
            )
        }

        images.getOrNull(2)?.let {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = getTintColor(it),
                modifier = Modifier
                    .size(size)
                    .align(
                        if (images.size == 3) Alignment.BottomCenter else Alignment.BottomStart
                    )
            )
        }

        images.getOrNull(3)?.let {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = getTintColor(it),
                modifier = Modifier
                    .size(size)
                    .align(Alignment.BottomEnd)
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

@Composable
private fun getTintColor(imageKey: String): Color {
    return when (imageKey) {
        "icon_red" -> Color.Red
        "icon_blue" -> Color.Blue
        "icon_green" -> Color.Green
        "icon_yellow" -> Color.Yellow
        else -> Color.Gray
    }
}
