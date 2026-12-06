package com.fox.f0x

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val ChatBackground = Color(0xFF050A13)
private val ChatPanel = Color(0xFF0C1626)
private val ChatBlue = Color(0xFF087DFF)
private val ChatIce = Color(0xFF8CEBFF)
private val ChatWhite = Color(0xFFF1F7FF)
private val ChatMuted = Color(0xFF8295AD)

private data class ChatMessage(
    val text: String,
    val fromUser: Boolean
)

@Composable
fun ConversationScreen() {
    var draft by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                text = "Hello! I'm F0X. My conversation interface is ready. My AI engine isn't connected yet, but we're building toward that.",
                fromUser = false
            )
        )
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun sendMessage() {
        val message = draft.trim()

        if (message.isNotEmpty()) {
            messages.add(ChatMessage(message, true))
            draft = ""

            messages.add(
                ChatMessage(
                    text = "Your message appeared successfully! I'm still waiting for my AI engine to be connected.",
                    fromUser = false
                )
            )

            scope.launch {
                listState.animateScrollToItem(messages.lastIndex)
            }
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        color = ChatBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // F0X header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        ChatPanel,
                        RoundedCornerShape(18.dp)
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FoxAvatar(modifier = Modifier.size(54.dp))

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "F0X",
                        color = ChatIce,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 4.sp
                    )

                    Text(
                        text = "YOUR PERSONAL ASSISTANT",
                        color = ChatMuted,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp
                    )
                }

                Surface(
                    color = Color(0xFF153A38),
                    shape = CircleShape
                ) {
                    Text(
                        text = "ONLINE",
                        color = Color(0xFF71E6BD),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 7.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Conversation area
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                state = listState,
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(messages) { message ->
                    MessageBubble(message)
                }
            }

            // Connection status
            Text(
                text = "AI ENGINE NOT CONNECTED • INTERFACE TEST MODE",
                color = ChatMuted,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            )

            // Message input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        ChatPanel,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = ChatWhite,
                        fontSize = 15.sp
                    ),
                    cursorBrush = SolidColor(ChatIce),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = { sendMessage() }
                    ),
                    decorationBox = { innerTextField ->
                        Box {
                            if (draft.isEmpty()) {
                                Text(
                                    text = "Message F0X...",
                                    color = ChatMuted,
                                    fontSize = 15.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                Button(
                    onClick = { sendMessage() },
                    enabled = draft.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChatBlue,
                        contentColor = ChatWhite
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 18.dp,
                        vertical = 12.dp
                    )
                ) {
                    Text(
                        text = "SEND",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "F0X  •  VERSION 0.2.0",
                color = ChatMuted,
                fontSize = 9.sp,
                letterSpacing = 2.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.86f),
            horizontalAlignment = if (message.fromUser) {
                Alignment.End
            } else {
                Alignment.Start
            }
        ) {
            Text(
                text = if (message.fromUser) "YOU" else "F0X",
                color = if (message.fromUser) ChatIce else ChatBlue,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(
                    horizontal = 8.dp,
                    vertical = 4.dp
                )
            )

            Surface(
                color = if (message.fromUser) {
                    Color(0xFF10315A)
                } else {
                    ChatPanel
                },
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (message.fromUser) 18.dp else 4.dp,
                    bottomEnd = if (message.fromUser) 4.dp else 18.dp
                )
            ) {
                Text(
                    text = message.text,
                    color = ChatWhite,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}
