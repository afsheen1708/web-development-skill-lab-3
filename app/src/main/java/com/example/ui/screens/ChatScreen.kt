package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ChatMessageRecord
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.BouncingPastelDots
import com.example.ui.components.CuteBotIcon
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelGradientBanner
import com.example.ui.components.PoppyBadge
import com.example.ui.components.QuickReplyChipRow
import com.example.ui.theme.DeepCoralInk
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.DeepMintInk
import com.example.ui.theme.PastelLavenderContainer
import com.example.ui.theme.PastelMintContainer
import com.example.ui.theme.PastelPeachContainer
import com.example.ui.theme.PoppyCoral
import com.example.ui.theme.PoppyIndigo
import com.example.ui.theme.PoppyMint
import com.example.ui.viewmodel.AiChatState
import com.example.ui.viewmodel.QuickReplyAction

@Composable
fun ChatScreen(
    profile: UserProfile,
    chatMessagesState: UiState<List<ChatMessageRecord>>,
    aiChatState: AiChatState,
    quickReplies: List<QuickReplyAction>,
    selectedQuickReplyId: String?,
    onQuickReplyClick: (QuickReplyAction) -> Unit,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    onEscalateToMentor: (String, String) -> Unit,
    onOpenContextEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var escalateDialogQuestion by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val messages = (chatMessagesState as? UiState.Success)?.data.orEmpty()
    val isBusy = aiChatState is AiChatState.Thinking || aiChatState is AiChatState.Streaming

    LaunchedEffect(messages.size, aiChatState) {
        if (messages.isNotEmpty() || isBusy) {
            val target = (messages.size + 1).coerceAtLeast(0)
            listState.animateScrollToItem(target)
        }
    }

    val mascotFloat = rememberInfiniteTransition(label = "mascot_bob")
    val bobOffset by mascotFloat.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_bob_offset"
    )

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hero_mascot_header") {
                PastelGradientBanner {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_bot_mascot),
                            contentDescription = "CampusBuddy mascot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .offset(y = bobOffset.dp)
                                .clip(RoundedCornerShape(22.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "CampusBuddy 24/7",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DeepIndigoInk
                                )
                                PoppyBadge(
                                    text = "ONLINE",
                                    containerColor = PastelMintContainer,
                                    contentColor = DeepMintInk
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tailored for ${profile.branch} • Sec ${profile.section} • ${if (profile.residenceType == "HOSTELER") "Hosteler" else "Day Scholar"}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = DeepIndigoInk.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(onClick = onOpenContextEditor)
                                        .testTag("edit_context_chip")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = PoppyIndigo, modifier = Modifier.size(16.dp))
                                        Text("Switch Branch", style = MaterialTheme.typography.labelMedium, color = DeepIndigoInk)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PastelPeachContainer,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            escalateDialogQuestion = messages.lastOrNull { it.sender == "USER" }?.text ?: ""
                                        }
                                        .testTag("ask_mentor_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PoppyCoral, modifier = Modifier.size(16.dp))
                                        Text("Mentor Handoff", style = MaterialTheme.typography.labelMedium, color = DeepCoralInk)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (messages.isEmpty() && aiChatState is AiChatState.Idle) {
                item(key = "welcome_bubble") {
                    BotBubbleCard(
                        text = "Hi ${profile.displayName}! I'm CampusBuddy. Tap any quick-reply chip below for Today's Timetable, Canteen Menu, Bus Timings, or Exam Cell — or ask me anything from CS-304 directions to SGPA math!",
                        quickTag = "Welcome",
                        onEscalate = { escalateDialogQuestion = "General fresher onboarding question" }
                    )
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.sender}_${it.text.hashCode()}" } }) { msg ->
                if (msg.sender == "USER") {
                    UserBubbleCard(text = msg.text, quickTag = msg.quickTag)
                } else {
                    BotBubbleCard(
                        text = msg.text,
                        quickTag = msg.quickTag,
                        escalated = msg.escalated,
                        onEscalate = {
                            val lastQuestion = messages.lastOrNull { it.sender == "USER" }?.text ?: msg.text
                            escalateDialogQuestion = lastQuestion
                        }
                    )
                }
            }

            item(key = "ai_live_state") {
                AnimatedContent(
                    targetState = aiChatState,
                    transitionSpec = {
                        (fadeIn(tween(220)) + expandVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy))) togetherWith
                            (fadeOut(tween(150)) + shrinkVertically())
                    },
                    label = "ai_live_transition"
                ) { state ->
                    when (state) {
                        AiChatState.Thinking -> {
                            PastelCard(
                                containerColor = PastelLavenderContainer.copy(alpha = 0.7f),
                                borderColor = PoppyIndigo.copy(alpha = 0.3f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CuteBotIcon(size = 24.dp)
                                    Text(
                                        text = "CampusBuddy is checking campus notes",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DeepIndigoInk
                                    )
                                    BouncingPastelDots()
                                }
                            }
                        }

                        is AiChatState.Streaming -> {
                            BotBubbleCard(
                                text = state.partialText,
                                quickTag = "Streaming...",
                                onEscalate = null
                            )
                        }

                        is AiChatState.Error -> {
                            PastelCard(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = onDismissError) { Text("Dismiss") }
                                    FilledTonalButton(
                                        onClick = {
                                            onDismissError()
                                            escalateDialogQuestion = messages.lastOrNull { it.sender == "USER" }?.text ?: "AI unavailable"
                                        }
                                    ) {
                                        Text("Ask Senior Mentor")
                                    }
                                }
                            }
                        }

                        AiChatState.Idle -> Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }

        // Dynamic Animated Quick-Reply Chips Row
        Surface(
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                QuickReplyChipRow(
                    actions = quickReplies,
                    selectedId = selectedQuickReplyId,
                    enabled = !isBusy,
                    onActionClick = onQuickReplyClick
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp, top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = onClearChat,
                            enabled = !isBusy,
                            modifier = Modifier.testTag("clear_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "Clear chat history",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Ask about CS-304, Wi-Fi, grading, clubs...") },
                        singleLine = true,
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PoppyIndigo,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (inputText.isNotBlank() && !isBusy) {
                                    onSendPrompt(inputText)
                                    inputText = ""
                                }
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field")
                    )

                    Surface(
                        shape = CircleShape,
                        color = if (inputText.isNotBlank() && !isBusy) PoppyIndigo else PastelLavenderContainer,
                        modifier = Modifier.size(50.dp)
                    ) {
                        IconButton(
                            onClick = {
                                if (inputText.isNotBlank() && !isBusy) {
                                    onSendPrompt(inputText)
                                    inputText = ""
                                }
                            },
                            enabled = inputText.isNotBlank() && !isBusy,
                            modifier = Modifier.testTag("send_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send question",
                                tint = if (inputText.isNotBlank() && !isBusy) MaterialTheme.colorScheme.onPrimary else PoppyIndigo
                            )
                        }
                    }
                }
            }
        }
    }

    if (escalateDialogQuestion != null) {
        var ticketText by remember(escalateDialogQuestion) { mutableStateOf(escalateDialogQuestion.orEmpty()) }
        AlertDialog(
            onDismissRequest = { escalateDialogQuestion = null },
            icon = { Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = PoppyCoral) },
            title = { Text("Human Mentor Handoff") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Send your question directly to our Senior Mentors & Student Helpdesk, or open Email / WhatsApp.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = ticketText,
                        onValueChange = { ticketText = it },
                        label = { Text("Your question for a senior mentor") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:helpdesk@campus.edu")
                                putExtra(Intent.EXTRA_SUBJECT, "Fresher Help Ticket (${profile.branch} Sec ${profile.section})")
                                putExtra(Intent.EXTRA_TEXT, ticketText)
                            }
                            context.startActivity(mailIntent)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Email Ticket")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (ticketText.trim().length >= 2) {
                            onEscalateToMentor(ticketText, "MENTOR_TICKET")
                            escalateDialogQuestion = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PoppyCoral)
                ) {
                    Text("Submit In-App Ticket")
                }
            },
            dismissButton = {
                TextButton(onClick = { escalateDialogQuestion = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun UserBubbleCard(text: String, quickTag: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 6.dp),
            color = PoppyIndigo,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                if (!quickTag.isNullOrBlank()) {
                    Text(
                        text = quickTag.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = PastelMintContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun BotBubbleCard(
    text: String,
    quickTag: String?,
    escalated: Boolean = false,
    onEscalate: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 6.dp, bottomEnd = 22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, if (escalated) PoppyCoral.copy(alpha = 0.45f) else PoppyIndigo.copy(alpha = 0.22f)),
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 330.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CuteBotIcon(size = 20.dp)
                    Text(
                        text = if (escalated) "Mentor Desk Ticket" else "CampusBuddy",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (escalated) PoppyCoral else PoppyIndigo
                    )
                    if (!quickTag.isNullOrBlank()) {
                        PoppyBadge(
                            text = quickTag,
                            containerColor = PastelLavenderContainer,
                            contentColor = DeepIndigoInk
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AnimatedVisibility(visible = onEscalate != null && !escalated) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { onEscalate?.invoke() },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp), tint = PoppyCoral)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ask Senior Mentor", style = MaterialTheme.typography.labelMedium, color = PoppyCoral)
                        }
                    }
                }
            }
        }
    }
}
