package com.codemon.sulrail.presentation.ui.screen.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.presentation.ui.component.CenterAlignedAppBarNoButtons
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.codemon.sulrail.R
import com.codemon.sulrail.presentation.theme.crown
import com.codemon.sulrail.presentation.ui.component.SulrailBottomNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatLobbyScreen(
    navController: NavController,
    viewModel: ChatLobbyViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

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
        bottomBar = {
            SulrailBottomNavigation(
                navController = navController,
                chatUnreadCount = totalUnreadCount
            )
        }
    ) { innerPadding ->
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
                             navController.navigate("chatRoom/${item.id}")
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
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.TopEnd
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                modifier = Modifier.size(56.dp)
            )
            if (chatItem.isHost) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_crown_fill),
                    contentDescription = "Group Leader",
                    tint = crown,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chatItem.title,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 18.sp)
            Text(
                text = chatItem.lastMessage,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 15.sp)
        }

        Column(horizontalAlignment = Alignment.End) {
            if (chatItem.unreadCount > 0) {
                Badge {
                    Text(text = chatItem.unreadCount.toString())
                }
            }
            Text(text = chatItem.formattedTime(), fontSize = 12.sp)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatLobbyScreenPreview() {
    val navController = rememberNavController()
    ChatLobbyScreen(navController = navController)
}
