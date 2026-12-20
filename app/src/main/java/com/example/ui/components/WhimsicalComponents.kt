package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ButtercreamYellow
import com.example.ui.theme.CottonPink
import com.example.ui.theme.DeepAmberInk
import com.example.ui.theme.DeepCoralInk
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.DeepMintInk
import com.example.ui.theme.DeepPinkInk
import com.example.ui.theme.DeepSkyInk
import com.example.ui.theme.PastelButterContainer
import com.example.ui.theme.PastelLavenderContainer
import com.example.ui.theme.PastelMintContainer
import com.example.ui.theme.PastelPeachContainer
import com.example.ui.theme.PastelPinkContainer
import com.example.ui.theme.PastelSkyContainer
import com.example.ui.theme.PoppyCoral
import com.example.ui.theme.PoppyIndigo
import com.example.ui.theme.PoppyMint
import com.example.ui.theme.SkyBlue
import com.example.ui.viewmodel.QuickReplyAction
import kotlinx.coroutines.delay

// --- Custom Cute Vector/Canvas Iconography ---

@Composable
fun CuteBotIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "CampusBot mascot icon" }
    ) {
        val w = this.size.width
        val h = this.size.height
        // Antenna stem & glowing bulb
        drawLine(
            color = PoppyIndigo,
            start = Offset(w * 0.5f, h * 0.22f),
            end = Offset(w * 0.5f, h * 0.08f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = PoppyMint,
            radius = w * 0.09f,
            center = Offset(w * 0.5f, h * 0.07f)
        )
        // Rounded robot face
        drawRoundRect(
            color = PastelLavenderContainer,
            topLeft = Offset(w * 0.14f, h * 0.22f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
        )
        drawRoundRect(
            color = PoppyIndigo,
            topLeft = Offset(w * 0.14f, h * 0.22f),
            size = Size(w * 0.72f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
            style = Stroke(width = w * 0.07f)
        )
        // Happy eyes
        drawCircle(color = DeepIndigoInk, radius = w * 0.07f, center = Offset(w * 0.36f, h * 0.48f))
        drawCircle(color = DeepIndigoInk, radius = w * 0.07f, center = Offset(w * 0.64f, h * 0.48f))
        // Rosy cheeks
        drawCircle(color = PoppyCoral.copy(alpha = 0.65f), radius = w * 0.065f, center = Offset(w * 0.27f, h * 0.60f))
        drawCircle(color = PoppyCoral.copy(alpha = 0.65f), radius = w * 0.065f, center = Offset(w * 0.73f, h * 0.60f))
        // Cute smile arc
        drawArc(
            color = DeepIndigoInk,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.38f, h * 0.54f),
            size = Size(w * 0.24f, h * 0.16f),
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun CuteMapPinIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Campus map pin icon" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val pinPath = Path().apply {
            moveTo(w * 0.5f, h * 0.92f)
            cubicTo(w * 0.16f, h * 0.62f, w * 0.14f, h * 0.34f, w * 0.24f, h * 0.20f)
            cubicTo(w * 0.35f, h * 0.06f, w * 0.65f, h * 0.06f, w * 0.76f, h * 0.20f)
            cubicTo(w * 0.86f, h * 0.34f, w * 0.84f, h * 0.62f, w * 0.5f, h * 0.92f)
            close()
        }
        drawPath(pinPath, color = PoppyCoral)
        drawCircle(color = Color.White, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.38f))
        drawCircle(color = ButtercreamYellow, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.38f))
    }
}

@Composable
fun CuteChecklistIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Fresher guide and checklist icon" }
    ) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = PastelMintContainer,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
        )
        drawRoundRect(
            color = PoppyMint,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.74f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = w * 0.07f)
        )
        drawRoundRect(
            color = ButtercreamYellow,
            topLeft = Offset(w * 0.34f, h * 0.08f),
            size = Size(w * 0.32f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        val checkPath = Path().apply {
            moveTo(w * 0.34f, h * 0.54f)
            lineTo(w * 0.46f, h * 0.66f)
            lineTo(w * 0.68f, h * 0.42f)
        }
        drawPath(checkPath, color = PoppyMint, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
    }
}

@Composable
fun CuteClubsIcon(modifier: Modifier = Modifier, size: Dp = 26.dp) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Campus clubs and community icon" }
    ) {
        val w = this.size.width
        val h = this.size.height
        // Cute pastel pennant flag
        drawLine(
            color = DeepPinkInk,
            start = Offset(w * 0.24f, h * 0.16f),
            end = Offset(w * 0.24f, h * 0.88f),
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        val flag = Path().apply {
            moveTo(w * 0.28f, h * 0.18f)
            lineTo(w * 0.84f, h * 0.36f)
            lineTo(w * 0.28f, h * 0.56f)
            close()
        }
        drawPath(flag, color = CottonPink)
        drawCircle(color = ButtercreamYellow, radius = w * 0.09f, center = Offset(w * 0.72f, h * 0.72f))
        drawCircle(color = SkyBlue, radius = w * 0.06f, center = Offset(w * 0.48f, h * 0.76f))
    }
}

@Composable
fun CuteSafetyHeartIcon(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Safety and SOS hub icon" }
    ) {
        val w = this.size.width
        val h = this.size.height
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.10f)
            lineTo(w * 0.85f, h * 0.24f)
            cubicTo(w * 0.85f, h * 0.62f, w * 0.68f, h * 0.82f, w * 0.5f, h * 0.92f)
            cubicTo(w * 0.32f, h * 0.82f, w * 0.15f, h * 0.62f, w * 0.15f, h * 0.24f)
            close()
        }
        drawPath(shield, color = PastelPeachContainer)
        drawPath(shield, color = PoppyCoral, style = Stroke(width = w * 0.08f))
        // Cute center heart dot
        drawCircle(color = PoppyCoral, radius = w * 0.11f, center = Offset(w * 0.43f, h * 0.45f))
        drawCircle(color = PoppyCoral, radius = w * 0.11f, center = Offset(w * 0.57f, h * 0.45f))
        val heartTip = Path().apply {
            moveTo(w * 0.33f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.67f, h * 0.48f)
            close()
        }
        drawPath(heartTip, color = PoppyCoral)
    }
}

// --- Playful Bouncing Pastel Loading Dots ---

@Composable
fun BouncingPastelDots(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "pastel_dots")
    val dotColors = listOf(PoppyIndigo, PoppyCoral, PoppyMint)
    Row(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dotColors.forEachIndexed { index, color ->
            val offsetY by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -8f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 420,
                        delayMillis = index * 120,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$index"
            )
            Box(
                modifier = Modifier
                    .offset(y = offsetY.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

// --- Dynamic Animated Quick-Reply Chips Row ---

@Composable
fun QuickReplyChipRow(
    actions: List<QuickReplyAction>,
    selectedId: String?,
    enabled: Boolean,
    onActionClick: (QuickReplyAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60)
        visible = true
    }

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("quick_reply_chip_row"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(actions, key = { _, item -> item.id }) { index, action ->
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(240, delayMillis = index * 55)) +
                    slideInHorizontally(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        initialOffsetX = { 48 }
                    ) +
                    scaleIn(initialScale = 0.85f)
            ) {
                QuickReplyAnimatedPill(
                    action = action,
                    selected = selectedId == action.id,
                    enabled = enabled,
                    onClick = { onActionClick(action) }
                )
            }
        }
    }
}

@Composable
private fun QuickReplyAnimatedPill(
    action: QuickReplyAction,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "chip_scale"
    )

    val (pastelBg, inkColor, accentColor, icon) = rememberChipStyle(action.id)
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor else pastelBg,
        animationSpec = tween(220),
        label = "chip_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else inkColor,
        animationSpec = tween(220),
        label = "chip_fg"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (selected) 0.dp else 1.5.dp,
            color = accentColor.copy(alpha = 0.35f)
        ),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = Modifier
            .scale(scale)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                onClick = onClick
            )
            .testTag("quick_reply_${action.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

private data class ChipVisualStyle(
    val container: Color,
    val ink: Color,
    val accent: Color,
    val icon: ImageVector
)

private fun rememberChipStyle(id: String): ChipVisualStyle = when (id) {
    "timetable" -> ChipVisualStyle(PastelLavenderContainer, DeepIndigoInk, PoppyIndigo, Icons.Rounded.Schedule)
    "canteen" -> ChipVisualStyle(PastelPeachContainer, DeepCoralInk, PoppyCoral, Icons.Rounded.Restaurant)
    "bus" -> ChipVisualStyle(PastelMintContainer, DeepMintInk, PoppyMint, Icons.Rounded.DirectionsBus)
    "exam_cell" -> ChipVisualStyle(PastelButterContainer, DeepAmberInk, Color(0xFFD98A00), Icons.Rounded.AssignmentTurnedIn)
    else -> ChipVisualStyle(PastelSkyContainer, DeepSkyInk, SkyBlue, Icons.Rounded.Wifi)
}

// --- Shared Pastel Surface Cards & Badges ---

@Composable
fun PastelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun PoppyBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun PastelGradientBanner(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        PastelLavenderContainer,
                        PastelPeachContainer.copy(alpha = 0.85f),
                        PastelMintContainer.copy(alpha = 0.7f)
                    )
                )
            )
            .padding(18.dp)
    ) {
        Column(content = content)
    }
}
