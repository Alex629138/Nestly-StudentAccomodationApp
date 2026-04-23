package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.studentaccomodationapp.data.Message as ChatMessage
import com.example.studentaccomodationapp.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesScreen(
    currentUserEmail: String,
    viewModel: AccommodationViewModel,
    onMessageClick: (Int, String, String) -> Unit,
    onBackClick: () -> Unit
) {
    val messages by viewModel.getAllMessagesForUser(currentUserEmail).collectAsState(initial = emptyList())

    val groupedMessages = messages.groupBy { it.accommodationId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Messages",
                        color = White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Black
                )
            )
        },
        containerColor = White
    ) { padding ->
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Blue),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Black
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No messages yet",
                        color = Black,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(White),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                groupedMessages.forEach { (accommodationId, msgs) ->
                    val latestMessage = msgs.maxByOrNull { it.timestamp }
                    val accommodation = viewModel.getAccommodationFromCache(accommodationId)
                    val otherPartyEmail = if (latestMessage?.senderEmail == currentUserEmail) {
                        latestMessage.receiverEmail
                    } else {
                        latestMessage?.senderEmail ?: ""
                    }
                    val unreadCount = msgs.count { !it.isRead && it.receiverEmail == currentUserEmail }

                    item(key = "header_$accommodationId") {
                        Text(
                            text = accommodation?.title ?: "Property #$accommodationId",
                            color = Black,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    items(msgs.sortedBy { it.timestamp }) { message ->
                        MessageThreadItem(
                            message = message,
                            isFromCurrentUser = message.senderEmail == currentUserEmail,
                            otherPartyEmail = otherPartyEmail,
                            onClick = {
                                onMessageClick(
                                    accommodationId,
                                    accommodation?.title ?: "Property",
                                    otherPartyEmail
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessageThreadItem(
    message: ChatMessage,
    isFromCurrentUser: Boolean,
    otherPartyEmail: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (message.isRead || isFromCurrentUser) Blue else Black
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Blue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = otherPartyEmail.firstOrNull()?.uppercase() ?: "?",
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = otherPartyEmail,
                    color = White,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = message.content,
                    color = White,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1
                )
            }
            Text(
                text = formatTimestamp(message.timestamp),
                color = White,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}