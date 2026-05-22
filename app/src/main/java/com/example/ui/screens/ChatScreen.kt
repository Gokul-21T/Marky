package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Attachment
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MessageEntity
import com.example.ui.theme.*
import com.example.viewmodel.RentMapViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatScreen(
    viewModel: RentMapViewModel,
    onBack: () -> Unit
) {
    val activeChat by viewModel.activeChat.collectAsState()
    val messages by viewModel.activeChatMessages.collectAsState()
    val scope = rememberCoroutineScope()
    var inputMessage by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Auto Scroll to bottom when new messages arrive
    LaunchedEffect(messages.size, activeChat?.isOwnerTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    if (activeChat == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active session", color = LightSlate)
        }
        return
    }

    val session = activeChat!!

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSlate)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. CHAT HEADER BLOCK WITH OWNER METADATA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceSlate)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GoldAmber),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = session.hostName.first().toString(),
                        color = BgSlate,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = session.hostName, color = CreamWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = session.hostRole, color = LightGold, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }

                IconButton(onClick = { /* Extra configuration settings */ }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Settings", tint = LightSlate)
                }
            }

            // 2. CHAT SCROLLING CONVERSATION LIST
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(messages) { msg ->
                    ChatBubble(msg = msg)
                }

                // Smooth simulated typing bubble
                if (session.isOwnerTyping) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(BorderSlate),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = session.hostName.first().toString(),
                                    color = LightSlate,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = BorderSlate),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${session.hostName} is typing...", 
                                        color = LightGold, 
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. INQUIRY TEMPLATE SHIELD
            if (session.showInquiryTemplates && messages.size < 4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Is this available?", "Can we visit this weekend?", "Is pet allowed?").forEach { phrase ->
                        Box(
                            modifier = Modifier
                                .border(1.dp, GoldAmber, RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.submitMessage(phrase)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("inquiry_chip_${phrase.lowercase().replace(" ","_")}")
                        ) {
                            Text(text = phrase, color = GoldAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 4. CHAT COMPOSER INPUT ACCESS BAR
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { /* Image attachment mockup */ }) {
                        Icon(Icons.Default.Attachment, contentDescription = "Add image", tint = LightSlate)
                    }

                    TextField(
                        value = inputMessage,
                        onValueChange = { inputMessage = it },
                        placeholder = { Text("Inquire with ${session.hostName}...", color = MediumSlate, fontSize = 14.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedTextColor = CreamWhite,
                            unfocusedTextColor = LightSlate,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_composer_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (inputMessage.isNotBlank()) {
                                viewModel.submitMessage(inputMessage)
                                inputMessage = ""
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GoldAmber)
                            .testTag("chat_send_message_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = BgSlate)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(msg: MessageEntity) {
    val isRenter = msg.isOutgoing
    val alignment = if (isRenter) Alignment.CenterEnd else Alignment.CenterStart
    val bg = if (isRenter) GoldAmber else SurfaceSlate
    val textColor = if (isRenter) BgSlate else CreamWhite
    
    val timeStr = remember(msg.timestamp) {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        sdf.format(Date(msg.timestamp))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = alignment
    ) {
        Column(
            horizontalAlignment = if (isRenter) Alignment.End else Alignment.Start
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = bg),
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isRenter) 16.dp else 2.dp,
                    bottomEnd = if (isRenter) 2.dp else 16.dp
                ),
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .testTag(if (isRenter) "outgoing_chat_bubble" else "incoming_chat_bubble")
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = msg.content,
                        color = textColor,
                        fontSize = 14.sp,
                        lineHeight = 18.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(text = timeStr, color = MediumSlate, fontSize = 9.sp)
                if (isRenter) {
                    Text(text = "• Seen", color = AccentBlue, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
