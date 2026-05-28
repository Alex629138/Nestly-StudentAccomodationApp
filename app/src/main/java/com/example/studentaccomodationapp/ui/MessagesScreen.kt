package com.example.studentaccomodationapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    val allMessages by viewModel.getAllMessagesForUser(currentUserEmail)
        .collectAsState(initial = emptyList())
    var selectedConversation by remember { mutableStateOf<String?>(null) }

    val conversations =
        allMessages.groupBy { "${it.accommodationId}_${if (it.senderEmail == currentUserEmail) it.receiverEmail else it.senderEmail}" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        selectedConversation?.let { key ->
                            val accId = key.substringBefore("_").toIntOrNull() ?: 0
                            val otherEmail = key.substringAfter("_")
                            val acc = viewModel.getAccommodationFromCache(accId)
                            acc?.title?.replace("+", " ") ?: otherEmail.substringBefore("@")
                        } ?: "Messages",
                        color = Black,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedConversation != null) {
                            selectedConversation = null
                        } else {
                            onBackClick()
                        }
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = White
                )
            )
        },
        containerColor = White
    ) { padding ->
        if (selectedConversation != null) {
            val accId = selectedConversation!!.substringBefore("_").toIntOrNull() ?: 0
            val otherEmail = selectedConversation!!.substringAfter("_")
            val acc = viewModel.getAccommodationFromCache(accId)

            ChatConversationView(
                accommodationId = accId,
                accommodationTitle = acc?.title ?: "Property",
                currentUserEmail = currentUserEmail,
                otherUserEmail = otherEmail,
                messages = allMessages.filter {
                    (it.accommodationId == accId) &&
                            (it.senderEmail == otherEmail || it.receiverEmail == otherEmail)
                },
                viewModel = viewModel,
                modifier = Modifier.padding(padding)
            )
        } else if (conversations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Email,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No messages yet",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "Contact a landlord from a property to start chatting",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodySmall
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
                items(conversations.keys.toList().sortedByDescending { key ->
                    conversations[key]?.maxOfOrNull { it.timestamp } ?: 0
                }) { conversationKey ->
                    val conversationMessages = conversations[conversationKey]!!
                    val accId = conversationKey.substringBefore("_").toIntOrNull() ?: 0
                    val otherEmail = conversationKey.substringAfter("_")
                    val accommodation = viewModel.getAccommodationFromCache(accId)
                    val latestMessage = conversationMessages.maxByOrNull { it.timestamp }
                    val unreadCount =
                        conversationMessages.count { !it.isRead && it.receiverEmail == currentUserEmail }
                    val isFromMe = latestMessage?.senderEmail == currentUserEmail

                    ConversationCard(
                        title = accommodation?.title?.replace("+", " ") ?: "Property #$accId",
                        location = accommodation?.location ?: "",
                        lastMessage = latestMessage,
                        lastMessageSender = if (isFromMe) "You" else otherEmail.substringBefore("@"),
                        unreadCount = unreadCount,
                        onClick = { selectedConversation = conversationKey }
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationCard(
    title: String,
    location: String,
    lastMessage: ChatMessage?,
    lastMessageSender: String,
    unreadCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (unreadCount > 0) Green.copy(alpha = 0.3f) else Blue.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Blue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    lastMessage?.let {
                        Text(
                            text = formatTimestamp(it.timestamp),
                            style = MaterialTheme.typography.titleSmall,
                            color = Black
                        )
                    }
                }

                Text(
                    text = location,
                    style = MaterialTheme.typography.titleSmall,
                    color = Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$lastMessageSender: ",
                        style = MaterialTheme.typography.titleMedium,
                        color = Black
                    )
                    Text(
                        text = lastMessage?.content ?: "",
                        style = MaterialTheme.typography.titleMedium,
                        color = Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (unreadCount > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = unreadCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Black,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ChatConversationView(
    accommodationId: Int,
    accommodationTitle: String,
    currentUserEmail: String,
    otherUserEmail: String,
    messages: List<ChatMessage>,
    viewModel: AccommodationViewModel,
    modifier: Modifier = Modifier
) {
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = modifier
        .fillMaxSize()
        .background(White)) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            state = listState,
            reverseLayout = false
        ) {
            items(messages.sortedBy { it.timestamp }) { message ->
                val isFromMe = message.senderEmail == currentUserEmail
                val senderName = if (isFromMe) "You" else message.senderEmail.substringBefore("@")

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isFromMe) Alignment.End else Alignment.Start
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = if (isFromMe) Black else Blue),
                        modifier = Modifier.widthIn(max = 280.dp),
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomStart = if (isFromMe) 12.dp else 4.dp,
                            bottomEnd = if (isFromMe) 4.dp else 12.dp
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            val textColor = White
                            Text(
                                text = senderName,
                                style = MaterialTheme.typography.titleLarge,
                                color = textColor.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = message.content,
                                style = MaterialTheme.typography.titleMedium,
                                color = textColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = formatTime(message.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = White
                                )
                                if (isFromMe) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = if (message.isRead) Icons.Default.Done else Icons.Default.Email,
                                        contentDescription = null,
                                        tint = if (message.isRead) textColor else textColor.copy(
                                            alpha = 0.5f
                                        ),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = White),
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = {
                        Text(
                            "Type a message...",
                            color = Black
                        )
                    },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Black,
                        unfocusedTextColor = Black,
                        focusedBorderColor = Blue,
                        unfocusedBorderColor = Black,
                        focusedLabelColor = Blue,
                        unfocusedLabelColor = Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = false,
                    maxLines = 3
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            viewModel.sendMessage(
                                ChatMessage(
                                    accommodationId = accommodationId,
                                    senderEmail = currentUserEmail,
                                    receiverEmail = otherUserEmail,
                                    content = messageText.trim()
                                )
                            )
                            messageText = ""
                        }
                    },
                    enabled = messageText.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .background(Blue, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = White
                    )
                }
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60_000 -> "Now"
        diff < 3_600_000 -> "${diff / 60_000}m"
        diff < 86_400_000 -> "${diff / 3_600_000}h"
        diff < 604_800_000 -> "${diff / 86_400_000}d"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}