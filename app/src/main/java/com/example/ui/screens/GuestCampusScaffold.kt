package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampusStaticData
import com.example.firebase.GoogleSignInButton
import com.example.ui.components.CuteBotIcon
import com.example.ui.components.CuteChecklistIcon
import com.example.ui.components.CuteClubsIcon
import com.example.ui.components.CuteMapPinIcon
import com.example.ui.components.CuteSafetyHeartIcon
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelGradientBanner
import com.example.ui.components.PoppyBadge
import com.example.ui.components.QuickReplyChipRow
import com.example.ui.theme.DeepCoralInk
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.DeepMintInk
import com.example.ui.theme.DeepPinkInk
import com.example.ui.theme.PastelButterContainer
import com.example.ui.theme.PastelLavenderContainer
import com.example.ui.theme.PastelMintContainer
import com.example.ui.theme.PastelPeachContainer
import com.example.ui.theme.PastelPinkContainer
import com.example.ui.theme.PoppyIndigo
import com.example.ui.theme.PoppyMint
import com.example.ui.viewmodel.QuickReplyAction

private data class GuestChatMsg(
    val id: String,
    val fromBot: Boolean,
    val tag: String,
    val text: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestCampusScaffold(
    onBackToWelcome: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSosSheet by remember { mutableStateOf(false) }
    var showSignInSheet by remember { mutableStateOf(false) }

    BackHandler {
        if (selectedTab != 0) selectedTab = 0 else onBackToWelcome()
    }

    val navLabels = listOf("Ask Bot", "Explore", "Guide", "Life")

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = PastelPeachContainer,
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showSosSheet = true }
                                .testTag("guest_sos_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CuteSafetyHeartIcon(size = 20.dp)
                                Text("SOS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = DeepCoralInk)
                            }
                        }
                    },
                    title = {
                        Text("CampusBuddy", style = MaterialTheme.typography.titleLarge, color = PoppyIndigo)
                    },
                    actions = {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = PastelLavenderContainer,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showSignInSheet = true }
                                .testTag("guest_signin_pill")
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                                Text("Guest • Sign In", style = MaterialTheme.typography.labelMedium, color = DeepIndigoInk)
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navLabels.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { GuestNavIcon(index) },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = PastelLavenderContainer),
                                modifier = Modifier.testTag("guest_nav_$index")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (isWide) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        navLabels.forEachIndexed { index, label ->
                            NavigationRailItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { GuestNavIcon(index) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    AnimatedContent(targetState = selectedTab, label = "guest_tab_content") { tab ->
                        when (tab) {
                            0 -> GuestBotTab(onOpenSignIn = { showSignInSheet = true })
                            1 -> ExploreScreen()
                            2 -> GuestGuideTab(onOpenSignIn = { showSignInSheet = true })
                            else -> GuestLifeTab(onOpenSignIn = { showSignInSheet = true })
                        }
                    }
                }
            }
        }
    }

    if (showSosSheet) {
        SafetySosSheet(onDismiss = { showSosSheet = false })
    }

    if (showSignInSheet) {
        ModalBottomSheet(onDismissRequest = { showSignInSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Unlock Full Student Access", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Sign in with Google to chat with live Gemini AI, sync your checklist across devices, apply to clubs, and post on Lost & Found.",
                    style = MaterialTheme.typography.bodyMedium
                )
                GoogleSignInButton(
                    onAuthSuccess = {
                        showSignInSheet = false
                        onAuthSuccess()
                    },
                    onAuthError = {}
                )
            }
        }
    }
}

@Composable
private fun GuestNavIcon(index: Int) {
    when (index) {
        0 -> CuteBotIcon(size = 24.dp)
        1 -> CuteMapPinIcon(size = 24.dp)
        2 -> CuteChecklistIcon(size = 24.dp)
        else -> CuteClubsIcon(size = 24.dp)
    }
}

@Composable
private fun GuestBotTab(onOpenSignIn: () -> Unit) {
    val quickReplies = remember {
        listOf(
            QuickReplyAction("timetable", "Today's Timetable", ""),
            QuickReplyAction("canteen", "Canteen Menu", ""),
            QuickReplyAction("bus", "Bus Timings", ""),
            QuickReplyAction("exam_cell", "Exam Cell", ""),
            QuickReplyAction("wifi", "Wi-Fi & ERP", "")
        )
    }
    var selectedQuickId by remember { mutableStateOf<String?>(null) }
    val messages = remember {
        mutableStateListOf(
            GuestChatMsg(
                id = "g_welcome",
                fromBot = true,
                tag = "Offline Preview",
                text = "Hi Fresher! You're in Guest Preview mode. Tap any quick-reply chip below for instant offline campus info, or sign in with Google for 24/7 live Gemini AI answers!"
            )
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PastelGradientBanner {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_bot_mascot),
                            contentDescription = "CampusBuddy mascot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(60.dp).clip(RoundedCornerShape(18.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CampusBuddy • Guest Mode", style = MaterialTheme.typography.titleMedium, color = DeepIndigoInk)
                            Text("Tap quick chips below or Sign In for custom AI chat.", style = MaterialTheme.typography.bodySmall, color = DeepIndigoInk)
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                PastelCard(
                    containerColor = if (msg.fromBot) MaterialTheme.colorScheme.surface else PastelLavenderContainer
                ) {
                    PoppyBadge(msg.tag, PastelMintContainer, DeepMintInk)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                }
            }

            item {
                PastelCard(containerColor = PastelPeachContainer.copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = DeepCoralInk)
                        Text("Want to ask custom questions to Gemini AI?", style = MaterialTheme.typography.titleSmall, color = DeepCoralInk)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PoppyIndigo,
                        modifier = Modifier.height(48.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onOpenSignIn)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text("Sign in with Google", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.background, tonalElevation = 2.dp) {
            QuickReplyChipRow(
                actions = quickReplies,
                selectedId = selectedQuickId,
                enabled = true,
                onActionClick = { action ->
                    selectedQuickId = action.id
                    val answer = when (action.id) {
                        "timetable" -> "Sample CSE Sec A Timetable:\n• 09:00 Math I (CS-101)\n• 10:05 Programming (CS-101)\n• 11:15 Digital Logic (CS-104)\n• 01:15 Core Studio Lab (AI-401)\nSign in to customize your exact branch & section!"
                        "canteen" -> "Today at Starlight Canteen & Mess:\n• Breakfast: Masala Dosa, Idli Sambar, Cold Brew\n• Lunch: Paneer Tikka Bowl, Jeera Rice & Dal\n• Evening: Pani Puri Bar, Cheese Corn Momos, Masala Chai"
                        "bus" -> "Bus Timings:\n• Route 1 North Express: 7:35 AM / 4:45 PM (On Time)\n• Route 2 East Loop: 7:40 AM / 4:45 PM\n• Night Shuttle: Library <-> Hostels every 15m (6:00 – 10:15 PM)"
                        "exam_cell" -> "Exam Cell (EXM-105, Admin Block 1F):\n• Open Mon–Fri 9:00 AM – 5:30 PM\n• 75% attendance required per subject\n• Grading: 10-point SGPA (40% Internal + 60% End-Sem)"
                        else -> "CampusNet-5G Wi-Fi Setup:\n• Select SSID 'CampusNet-5G'\n• Auth: PEAP / MSCHAPv2\n• Login with University Roll No & ERP password (helpdesk in CS Atrium)."
                    }
                    messages.add(
                        GuestChatMsg(
                            id = "g_${System.nanoTime()}",
                            fromBot = true,
                            tag = action.label,
                            text = answer
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun GuestGuideTab(onOpenSignIn: () -> Unit) {
    val checked = remember { mutableStateMapOf<String, Boolean>() }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PastelCard(containerColor = PastelLavenderContainer.copy(alpha = 0.7f)) {
                Text("Guest Checklist & First-Day FAQs", style = MaterialTheme.typography.titleLarge, color = DeepIndigoInk)
                Text("Try tapping items below. Sign in with Google to sync progress & unlock your full section timetable.", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PoppyIndigo,
                    modifier = Modifier.height(48.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onOpenSignIn)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text("Sign in to Unlock Timetable & Sync", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }

        items(CampusStaticData.checklistTemplates.take(6), key = { it.key }) { tpl ->
            val isDone = checked[tpl.key] == true
            PastelCard(containerColor = if (isDone) PastelMintContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { checked[tpl.key] = !isDone },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = isDone,
                        onCheckedChange = { checked[tpl.key] = it },
                        colors = CheckboxDefaults.colors(checkedColor = PoppyMint)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tpl.title, style = MaterialTheme.typography.titleSmall)
                        Text("${tpl.category} • ${tpl.officeLocation}", style = MaterialTheme.typography.bodySmall)
                    }
                    Icon(
                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isDone) PoppyMint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(CampusStaticData.firstDayEssentials, key = { it.id }) { guide ->
            PastelCard(containerColor = PastelButterContainer.copy(alpha = 0.5f)) {
                Text(guide.title, style = MaterialTheme.typography.titleMedium)
                Text(guide.summary, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun GuestLifeTab(onOpenSignIn: () -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PastelCard(containerColor = PastelPinkContainer.copy(alpha = 0.7f)) {
                Text("Campus Notices & Clubs", style = MaterialTheme.typography.titleLarge, color = DeepPinkInk)
                Text("Sign in with Google to submit club recruitment forms or post Lost & Found items.", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PoppyIndigo,
                    modifier = Modifier.height(48.dp).clip(RoundedCornerShape(16.dp)).clickable(onClick = onOpenSignIn)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                        Text("Sign in with Google", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }

        items(CampusStaticData.defaultAnnouncements, key = { it.id }) { notice ->
            PastelCard {
                PoppyBadge(notice.category, PastelLavenderContainer, DeepIndigoInk)
                Spacer(modifier = Modifier.height(4.dp))
                Text(notice.title, style = MaterialTheme.typography.titleMedium)
                Text(notice.body, style = MaterialTheme.typography.bodySmall)
            }
        }

        items(CampusStaticData.campusClubs, key = { it.id }) { club ->
            PastelCard {
                PoppyBadge(club.category, PastelPinkContainer, DeepPinkInk)
                Spacer(modifier = Modifier.height(4.dp))
                Text(club.name, style = MaterialTheme.typography.titleMedium)
                Text("${club.tagline} • ${club.meetingSpot}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
