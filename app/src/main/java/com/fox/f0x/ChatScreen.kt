package com.fox.f0x

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Background = Color(0xFF050A13)
private val Panel = Color(0xFF0C1626)
private val Blue = Color(0xFF087DFF)
private val Ice = Color(0xFF8CEBFF)
private val White = Color(0xFFF1F7FF)
private val Muted = Color(0xFF8295AD)

private data class ChatMessage(
    val text: String,
    val fromUser: Boolean
)

private enum class AssistantPage {
    CONVERSATION,
    HISTORY,
    SETTINGS,
    MODEL,
    VOICE,
    MEMORY,
    KNOWLEDGE,
    RESEARCH,
    SKILLS,
    DEVELOPMENT,
    BACKUP,
    PERSONALITY,
    PHONE,
    PERMISSIONS,
    BACKGROUND,
    PRIVACY,
    ABOUT
}

@Composable
fun ConversationScreen() {
    var page by remember { mutableStateOf(AssistantPage.CONVERSATION) }
    var draft by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun sendMessage() {
        val message = draft.trim()
        if (message.isNotEmpty()) {
            messages.add(ChatMessage(message, fromUser = true))
            draft = ""
            scope.launch {
                if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF07111F), Background, Color(0xFF03070D))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Header(page = page, onNavigate = { page = it })

        when (page) {
            AssistantPage.CONVERSATION -> ConversationContent(
                draft = draft,
                onDraftChange = { draft = it },
                onSend = ::sendMessage,
                messages = messages,
                listState = listState,
                onNavigate = { page = it }
            )
            AssistantPage.HISTORY -> HistoryPage(messages, onBack = { page = AssistantPage.CONVERSATION })
            AssistantPage.SETTINGS -> SettingsPage(onNavigate = { page = it })
            else -> {
                val info = pageInfo(page)
                InformationPage(
                    title = info.title,
                    status = info.status,
                    details = info.details,
                    onBack = { page = AssistantPage.SETTINGS }
                )
            }
        }
    }
}

@Composable
private fun Header(page: AssistantPage, onNavigate: (AssistantPage) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel.copy(alpha = 0.92f), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (page != AssistantPage.CONVERSATION) {
            TextButton(onClick = { onNavigate(AssistantPage.CONVERSATION) }) {
                Text("BACK", color = Ice, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(4.dp))
        } else {
            FoxAvatar(modifier = Modifier.size(42.dp))
            Spacer(modifier = Modifier.width(9.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (page == AssistantPage.CONVERSATION) "F0X" else pageTitle(page),
                color = Ice,
                fontSize = if (page == AssistantPage.CONVERSATION) 21.sp else 13.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Text(
                text = if (page == AssistantPage.CONVERSATION) "LOCAL CORE · NOT CONNECTED" else "F0X · DEVICE-LOCAL",
                color = Muted,
                fontSize = 8.sp,
                letterSpacing = 0.8.sp
            )
        }

        if (page == AssistantPage.CONVERSATION) {
            TextButton(onClick = { onNavigate(AssistantPage.SETTINGS) }) {
                Text("MENU", color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ConversationContent(
    draft: String,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    messages: List<ChatMessage>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onNavigate: (AssistantPage) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.9f),
            contentAlignment = Alignment.Center
        ) {
            FoxAvatar(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .size(240.dp)
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "READY WHEN YOU ARE",
                    color = Ice,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Local AI is not connected",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.65f),
            color = Color.Transparent
        ) {
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your messages will appear here.\nF0X cannot generate a reply yet.",
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { message -> MessageBubble(message) }
                }
            }
        }

        Text(
            text = "INFERENCE UNAVAILABLE · MESSAGES ARE NOT SAVED",
            color = Muted,
            fontSize = 8.sp,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(18.dp))
                .padding(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.semantics {
                    contentDescription = "Voice input unavailable"
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Text("MIC", fontSize = 9.sp)
            }

            BasicTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = White,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(Ice),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                decorationBox = { innerTextField ->
                    Box {
                        if (draft.isEmpty()) {
                            Text("Message F0X...", color = Muted, fontSize = 14.sp)
                        }
                        innerTextField()
                    }
                }
            )

            Button(
                onClick = onSend,
                enabled = draft.isNotBlank(),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue,
                    contentColor = White
                ),
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 11.dp)
            ) {
                Text("SEND", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { onNavigate(AssistantPage.HISTORY) }) {
                Text("HISTORY", color = Muted, fontSize = 9.sp)
            }
            TextButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.semantics {
                    contentDescription = "Spoken responses unavailable"
                }
            ) {
                Text("SPEAK · UNAVAILABLE", color = Muted, fontSize = 9.sp)
            }
            TextButton(onClick = { onNavigate(AssistantPage.SETTINGS) }) {
                Text("SETTINGS", color = Muted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun HistoryPage(messages: List<ChatMessage>, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(top = 20.dp)) {
        PageTitle("CONVERSATION HISTORY", "CURRENT APP SESSION ONLY")
        Spacer(modifier = Modifier.height(12.dp))
        if (messages.isEmpty()) {
            InfoCard("No messages in this session.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages) { MessageBubble(it) }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "History is not persisted and will be lost when the app process ends.",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onBack) { Text("BACK TO F0X", color = Ice) }
    }
}

@Composable
private fun SettingsPage(onNavigate: (AssistantPage) -> Unit) {
    val links = listOf(
        Triple("MODEL MANAGEMENT", "No model installed", AssistantPage.MODEL),
        Triple("VOICE", "Recognition and speech unavailable", AssistantPage.VOICE),
        Triple("MEMORY", "Persistent memory unavailable", AssistantPage.MEMORY),
        Triple("KNOWLEDGE LIBRARY", "Local search not connected", AssistantPage.KNOWLEDGE),
        Triple("INTERNET RESEARCH", "Not implemented", AssistantPage.RESEARCH),
        Triple("SKILLS", "No skills installed", AssistantPage.SKILLS),
        Triple("SELF-DEVELOPMENT", "Not implemented", AssistantPage.DEVELOPMENT),
        Triple("BACKUP & RESTORE", "Not implemented", AssistantPage.BACKUP),
        Triple("PERSONALITY", "Settings are not persistent", AssistantPage.PERSONALITY),
        Triple("PHONE INTEGRATIONS", "No actions connected", AssistantPage.PHONE),
        Triple("PERMISSIONS", "No sensitive permissions requested", AssistantPage.PERMISSIONS),
        Triple("BACKGROUND ACTIVITY", "Not implemented", AssistantPage.BACKGROUND),
        Triple("PRIVACY & SECURITY", "Local prototype status", AssistantPage.PRIVACY),
        Triple("ABOUT F0X", "Project status", AssistantPage.ABOUT)
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 12.dp)
    ) {
        item { PageTitle("SETTINGS", "DEVICE-LOCAL CONTROLS") }
        items(links) { (title, subtitle, page) ->
            SettingsLink(title, subtitle, page, onNavigate)
        }
    }
}

@Composable
private fun SettingsLink(
    title: String,
    subtitle: String,
    page: AssistantPage,
    onNavigate: (AssistantPage) -> Unit
) {
    TextButton(
        onClick = { onNavigate(page) },
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(title, color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun InformationPage(
    title: String,
    status: String,
    details: String,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(top = 20.dp)) {
        PageTitle(title, "F0X · CURRENT BUILD STATUS")
        Spacer(modifier = Modifier.height(16.dp))
        InfoCard(status)
        Spacer(modifier = Modifier.height(12.dp))
        Text(details, color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onBack) { Text("BACK TO SETTINGS", color = Ice) }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Column {
        Text(title, color = Ice, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Text(subtitle, color = Muted, fontSize = 9.sp, letterSpacing = 0.7.sp)
    }
}

@Composable
private fun InfoCard(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Panel,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = text,
            color = Ice,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (message.fromUser) Color(0xFF10315A) else Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (message.fromUser) "YOU" else "F0X",
                    color = if (message.fromUser) Ice else Blue,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(message.text, color = White, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}

private fun pageTitle(page: AssistantPage): String = when (page) {
    AssistantPage.CONVERSATION -> "F0X"
    AssistantPage.HISTORY -> "HISTORY"
    AssistantPage.SETTINGS -> "SETTINGS"
    AssistantPage.MODEL -> "MODEL"
    AssistantPage.VOICE -> "VOICE"
    AssistantPage.MEMORY -> "MEMORY"
    AssistantPage.KNOWLEDGE -> "KNOWLEDGE"
    AssistantPage.RESEARCH -> "RESEARCH"
    AssistantPage.SKILLS -> "SKILLS"
    AssistantPage.DEVELOPMENT -> "DEVELOPMENT"
    AssistantPage.BACKUP -> "BACKUP"
    AssistantPage.PERSONALITY -> "PERSONALITY"
    AssistantPage.PHONE -> "PHONE INTEGRATIONS"
    AssistantPage.PERMISSIONS -> "PERMISSIONS"
    AssistantPage.BACKGROUND -> "BACKGROUND ACTIVITY"
    AssistantPage.PRIVACY -> "PRIVACY"
    AssistantPage.ABOUT -> "ABOUT"
}

private data class PageInfo(
    val title: String,
    val status: String,
    val details: String
)

private fun pageInfo(page: AssistantPage): PageInfo = when (page) {
    AssistantPage.MODEL -> PageInfo(
        "MODEL MANAGEMENT",
        "NO MODEL INSTALLED",
        "Model discovery, verified downloads, and local inference are not connected yet. No download is offered until its source, license, and checksum can be verified."
    )
    AssistantPage.VOICE -> PageInfo(
        "VOICE",
        "VOICE ENGINES NOT CONNECTED",
        "Offline speech recognition and speech output are not available in this build. Voice controls remain disabled; no microphone audio is recorded."
    )
    AssistantPage.MEMORY -> PageInfo(
        "MEMORY",
        "PERSISTENT MEMORY NOT AVAILABLE",
        "Conversation storage and user-managed long-term memory are not connected. Messages on the conversation screen exist only for this app session."
    )
    AssistantPage.KNOWLEDGE -> PageInfo(
        "KNOWLEDGE LIBRARY",
        "LOCAL KNOWLEDGE STORE NOT CONNECTED",
        "F0X does not yet save, index, or retrieve learned facts and their source references."
    )
    AssistantPage.RESEARCH -> PageInfo(
        "INTERNET RESEARCH",
        "NOT IMPLEMENTED",
        "This build has no network permission or source retrieval feature. Research results and citations are not available."
    )
    AssistantPage.SKILLS -> PageInfo(
        "SKILLS",
        "NO SKILLS INSTALLED",
        "The permission-aware skill system and Android actions are not implemented."
    )
    AssistantPage.DEVELOPMENT -> PageInfo(
        "SELF-DEVELOPMENT",
        "NOT IMPLEMENTED",
        "F0X cannot research, create, test, or install skills from this build."
    )
    AssistantPage.BACKUP -> PageInfo(
        "BACKUP & RESTORE",
        "NOT IMPLEMENTED",
        "Backup creation, encryption, integrity checks, and restore are not available."
    )
    AssistantPage.PERSONALITY -> PageInfo(
        "PERSONALITY",
        "CONFIGURATION NOT PERSISTED",
        "F0X's adjustable personality configuration is not available yet."
    )
    AssistantPage.PHONE -> PageInfo(
        "PHONE INTEGRATIONS",
        "NO PHONE ACTIONS CONNECTED",
        "F0X does not yet launch apps, create reminders, or access contacts, calendar, notifications, or device settings."
    )
    AssistantPage.PERMISSIONS -> PageInfo(
        "PERMISSIONS",
        "NO SENSITIVE PERMISSIONS REQUESTED",
        "This build requests no microphone, contacts, location, calendar, or phone-action permissions."
    )
    AssistantPage.BACKGROUND -> PageInfo(
        "BACKGROUND ACTIVITY",
        "NOT IMPLEMENTED",
        "F0X does not run background jobs or listen for wake phrases."
    )
    AssistantPage.PRIVACY -> PageInfo(
        "PRIVACY & SECURITY",
        "LOCAL PROTOTYPE",
        "The app currently requests no network or microphone permission. Conversation text is held only in app memory for this session and is not sent to an AI service."
    )
    AssistantPage.ABOUT -> PageInfo(
        "ABOUT F0X",
        "LOCAL-FIRST ASSISTANT IN DEVELOPMENT",
        "F0X is designed to run on your device. This prototype does not connect to an AI service or send conversation text over the network."
    )
    AssistantPage.CONVERSATION,
    AssistantPage.HISTORY,
    AssistantPage.SETTINGS -> PageInfo("F0X", "NOT AVAILABLE", "")
}
