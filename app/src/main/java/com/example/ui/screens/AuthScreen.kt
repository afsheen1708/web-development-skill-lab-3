package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampusStaticData
import com.example.firebase.GoogleSignInButton
import com.example.ui.components.CuteBotIcon
import com.example.ui.components.CuteMapPinIcon
import com.example.ui.components.CuteSafetyHeartIcon
import com.example.ui.components.PastelCard
import com.example.ui.components.PoppyBadge
import com.example.ui.theme.ButtercreamYellow
import com.example.ui.theme.DeepAmberInk
import com.example.ui.theme.DeepCoralInk
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.DeepMintInk
import com.example.ui.theme.PastelButterContainer
import com.example.ui.theme.PastelLavenderContainer
import com.example.ui.theme.PastelMintContainer
import com.example.ui.theme.PastelPeachContainer
import com.example.ui.theme.PoppyCoral
import com.example.ui.theme.PoppyIndigo

private enum class WelcomeSheetMode {
    NONE,
    FAQ_PREVIEW,
    MAP_PREVIEW,
    SOS_HUB
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var authError by remember { mutableStateOf<String?>(null) }
    var sheetMode by remember { mutableStateOf(WelcomeSheetMode.NONE) }
    var showGuestTabs by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (showGuestTabs) {
        GuestCampusScaffold(
            onBackToWelcome = { showGuestTabs = false },
            onAuthSuccess = onAuthSuccess
        )
        return
    }

    val floatTransition = rememberInfiniteTransition(label = "welcome_float")
    val floatOffset by floatTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "welcome_offset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        PastelLavenderContainer.copy(alpha = 0.45f),
                        PastelPeachContainer.copy(alpha = 0.35f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CuteBotIcon(size = 34.dp)
                PoppyBadge(
                    text = "FRESHERS' GUIDE BOT",
                    containerColor = PastelMintContainer,
                    contentColor = DeepMintInk
                )
            }

            Image(
                painter = painterResource(id = R.drawable.img_onboarding_welcome),
                contentDescription = "Playful fresher starter kit illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .offset(y = floatOffset.dp)
                    .clip(RoundedCornerShape(30.dp))
            )

            Text(
                text = "Hey Fresher, Welcome to CampusBuddy!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Your 24/7 AI campus sidekick for rooms, Wi-Fi, grading, canteens, bus routes, clubs, and instant SOS safety.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureTeaserChip(
                    label = "AI Chat",
                    bg = PastelLavenderContainer,
                    ink = DeepIndigoInk,
                    onClick = { sheetMode = WelcomeSheetMode.FAQ_PREVIEW },
                    modifier = Modifier.weight(1f).testTag("welcome_ai_chip")
                ) { CuteBotIcon(size = 20.dp) }
                FeatureTeaserChip(
                    label = "Campus Map",
                    bg = PastelPeachContainer,
                    ink = DeepCoralInk,
                    onClick = { sheetMode = WelcomeSheetMode.MAP_PREVIEW },
                    modifier = Modifier.weight(1f).testTag("welcome_map_chip")
                ) { CuteMapPinIcon(size = 20.dp) }
                FeatureTeaserChip(
                    label = "SOS Hub",
                    bg = PastelMintContainer,
                    ink = DeepMintInk,
                    onClick = { sheetMode = WelcomeSheetMode.SOS_HUB },
                    modifier = Modifier.weight(1f).testTag("welcome_sos_chip")
                ) { CuteSafetyHeartIcon(size = 20.dp) }
            }

            PastelCard(
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = PoppyIndigo.copy(alpha = 0.25f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = PoppyIndigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Sign in to sync your branch, checklist & AI chat",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                GoogleSignInButton(
                    onAuthSuccess = {
                        authError = null
                        onAuthSuccess()
                    },
                    onAuthError = { message ->
                        authError = message
                    }
                )
                AnimatedVisibility(visible = authError != null) {
                    Text(
                        text = authError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }

            Button(
                onClick = { showGuestTabs = true },
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtercreamYellow,
                    contentColor = DeepAmberInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("guest_peek_button")
            ) {
                CuteBotIcon(size = 20.dp)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Browse as Guest (Open 4 Tabs)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    when (sheetMode) {
        WelcomeSheetMode.SOS_HUB -> {
            SafetySosSheet(onDismiss = { sheetMode = WelcomeSheetMode.NONE })
        }

        WelcomeSheetMode.MAP_PREVIEW -> {
            ModalBottomSheet(onDismissRequest = { sheetMode = WelcomeSheetMode.NONE }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                ) {
                    ExploreScreen()
                }
            }
        }

        WelcomeSheetMode.FAQ_PREVIEW -> {
            ModalBottomSheet(onDismissRequest = { sheetMode = WelcomeSheetMode.NONE }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Offline FAQs & Quick Peek",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { sheetMode = WelcomeSheetMode.NONE }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close public peek")
                        }
                    }
                    PastelCard(containerColor = PastelMintContainer.copy(alpha = 0.6f)) {
                        Text("Sign in with Google for 24/7 AI Chat", style = MaterialTheme.typography.titleSmall, color = DeepMintInk)
                        Text(
                            "Once signed in, CampusBuddy tailors answers to your branch, section, and Hosteler/Day Scholar status with live quick-reply chips.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepMintInk
                        )
                    }
                    CampusStaticData.emergencyContacts.take(3).forEach { contact ->
                        PastelCard(containerColor = PastelPeachContainer) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(contact.title, style = MaterialTheme.typography.titleSmall, color = DeepCoralInk)
                                    Text(contact.subtitle, style = MaterialTheme.typography.bodySmall, color = DeepCoralInk)
                                }
                                IconButton(
                                    onClick = {
                                        context.startActivity(
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}"))
                                        )
                                    }
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Dial ${contact.title}", tint = PoppyCoral)
                                }
                            }
                        }
                    }
                    CampusStaticData.firstDayEssentials.forEach { guide ->
                        PastelCard(containerColor = PastelLavenderContainer.copy(alpha = 0.6f)) {
                            Text(guide.title, style = MaterialTheme.typography.titleSmall, color = DeepIndigoInk)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(guide.summary, style = MaterialTheme.typography.bodySmall, color = DeepIndigoInk)
                        }
                    }
                }
            }
        }

        WelcomeSheetMode.NONE -> Unit
    }
}

@Composable
private fun FeatureTeaserChip(
    label: String,
    bg: androidx.compose.ui.graphics.Color,
    ink: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            icon()
            Spacer(modifier = Modifier.size(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = ink)
        }
    }
}
