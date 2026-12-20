package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CampusStaticData
import com.example.model.ChecklistProgress
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.CuteChecklistIcon
import com.example.ui.components.PastelCard
import com.example.ui.components.PastelGradientBanner
import com.example.ui.components.PoppyBadge
import com.example.ui.theme.DeepAmberInk
import com.example.ui.theme.DeepCoralInk
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.DeepMintInk
import com.example.ui.theme.PastelButterContainer
import com.example.ui.theme.PastelLavenderContainer
import com.example.ui.theme.PastelMintContainer
import com.example.ui.theme.PastelPeachContainer
import com.example.ui.theme.PastelSkyContainer
import com.example.ui.theme.PoppyCoral
import com.example.ui.theme.PoppyIndigo
import com.example.ui.theme.PoppyMint

@Composable
fun GuideScreen(
    profile: UserProfile,
    roleMode: UserRole,
    checklistState: UiState<List<ChecklistProgress>>,
    onToggleChecklist: (String, String, String, Boolean) -> Unit,
    onOpenProfileVerify: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sections = listOf("Checklist", "Timetable", "Faculty", "Bus & Mess", "Orientation", "Calendar")
    var selectedSection by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CuteChecklistIcon(size = 28.dp)
                Text("Fresher Hub & Academics", style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(sections) { index, title ->
                    FilterChip(
                        selected = selectedSection == index,
                        onClick = { selectedSection = index },
                        label = { Text(title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PoppyIndigo,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("guide_tab_$index")
                    )
                }
            }
        }

        AnimatedContent(targetState = selectedSection, label = "guide_section") { tab ->
            when (tab) {
                0 -> ChecklistAndEssentialsTab(profile, checklistState, onToggleChecklist)
                1 -> TimetableTab(profile, roleMode, onOpenProfileVerify)
                2 -> FacultyTab(roleMode, onOpenProfileVerify)
                3 -> BusAndMessTab()
                4 -> OrientationTab()
                else -> CalendarTab()
            }
        }
    }
}

@Composable
private fun ChecklistAndEssentialsTab(
    profile: UserProfile,
    checklistState: UiState<List<ChecklistProgress>>,
    onToggleChecklist: (String, String, String, Boolean) -> Unit
) {
    val savedMap = remember(checklistState) {
        (checklistState as? UiState.Success)?.data.orEmpty().associateBy { it.itemKey }
    }
    val relevantTemplates = remember(profile.residenceType) {
        CampusStaticData.checklistTemplates.filter { tpl ->
            when (profile.residenceType) {
                "HOSTELER" -> !tpl.dayScholarOnly
                else -> !tpl.hostelerOnly
            }
        }
    }
    val completedCount = relevantTemplates.count { savedMap[it.key]?.completed == true }
    val progress = if (relevantTemplates.isEmpty()) 0f else completedCount.toFloat() / relevantTemplates.size

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PastelGradientBanner {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Admission & Tech Tracker", style = MaterialTheme.typography.titleLarge, color = DeepIndigoInk)
                        Text(
                            "$completedCount of ${relevantTemplates.size} fresher steps complete",
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepIndigoInk.copy(alpha = 0.8f)
                        )
                    }
                    PoppyBadge(
                        text = "${(progress * 100).toInt()}%",
                        containerColor = PastelMintContainer,
                        contentColor = DeepMintInk
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = PoppyMint,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        if (checklistState is UiState.Loading) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) { CircularProgressIndicator() }
            }
        }

        items(relevantTemplates, key = { it.key }) { tpl ->
            val isDone = savedMap[tpl.key]?.completed == true
            PastelCard(
                containerColor = if (isDone) PastelMintContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface,
                borderColor = if (isDone) PoppyMint.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleChecklist(tpl.key, tpl.title, tpl.category, !isDone) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = isDone,
                        onCheckedChange = { checked -> onToggleChecklist(tpl.key, tpl.title, tpl.category, checked) },
                        colors = CheckboxDefaults.colors(checkedColor = PoppyMint)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tpl.title, style = MaterialTheme.typography.titleSmall)
                        Text(tpl.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        PoppyBadge(
                            text = "${tpl.category} • ${tpl.officeLocation}",
                            containerColor = PastelLavenderContainer,
                            contentColor = DeepIndigoInk
                        )
                    }
                    Icon(
                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (isDone) "Completed" else "Pending",
                        tint = if (isDone) PoppyMint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("First-Day Essentials & Grading", style = MaterialTheme.typography.titleLarge)
        }

        items(CampusStaticData.firstDayEssentials, key = { it.id }) { guide ->
            PastelCard(containerColor = PastelButterContainer.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(guide.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    PoppyBadge(guide.badge, PastelPeachContainer, DeepCoralInk)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(guide.summary, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(6.dp))
                guide.bullets.forEach { bullet ->
                    Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun TimetableTab(
    profile: UserProfile,
    roleMode: UserRole,
    onOpenProfileVerify: () -> Unit
) {
    val slots = remember(profile.branch, profile.section) {
        CampusStaticData.getTimetableFor(profile.branch, profile.section)
    }
    val nextClassIndex = remember(slots) { CampusStaticData.findNextClassIndex(slots) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PastelCard(containerColor = PastelLavenderContainer.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${profile.branch} • Section ${profile.section}", style = MaterialTheme.typography.titleLarge, color = DeepIndigoInk)
                        Text("Today's Live Class Schedule", style = MaterialTheme.typography.bodySmall, color = DeepIndigoInk)
                    }
                    PoppyBadge(roleMode.label, PastelMintContainer, DeepMintInk)
                }
            }
        }

        if (roleMode == UserRole.GUEST) {
            item {
                PastelCard(containerColor = PastelPeachContainer) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = DeepCoralInk)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Guest Preview Mode", style = MaterialTheme.typography.titleSmall, color = DeepCoralInk)
                            Text(
                                "Switch to Verified Student in Profile to unlock full lab batches & live faculty contacts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepCoralInk
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PoppyCoral,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenProfileVerify)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text("Verify Student Profile", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondary)
                        }
                    }
                }
            }
        }

        itemsIndexed(slots) { index, slot ->
            val isNext = index == nextClassIndex
            PastelCard(
                containerColor = if (isNext) PastelMintContainer else MaterialTheme.colorScheme.surface,
                borderColor = if (isNext) PoppyMint else MaterialTheme.colorScheme.outline
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = if (isNext) DeepMintInk else PoppyIndigo, modifier = Modifier.size(16.dp))
                        Text(slot.timeRange, style = MaterialTheme.typography.labelLarge, color = if (isNext) DeepMintInk else PoppyIndigo)
                    }
                    PoppyBadge(
                        text = if (isNext) "UP NEXT" else slot.slotType.uppercase(),
                        containerColor = if (isNext) PoppyMint else PastelLavenderContainer,
                        contentColor = if (isNext) MaterialTheme.colorScheme.onTertiary else DeepIndigoInk
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(slot.subject, style = MaterialTheme.typography.titleMedium)
                Text("Room: ${slot.roomCode} • ${slot.faculty}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun FacultyTab(
    roleMode: UserRole,
    onOpenProfileVerify: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val context = LocalContext.current
    val filtered = remember(search) {
        if (search.isBlank()) CampusStaticData.facultyDirectory
        else CampusStaticData.facultyDirectory.filter {
            it.name.contains(search, true) || it.department.contains(search, true) || it.roleTitle.contains(search, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search HODs, advisors, cabins...") },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { fac ->
                PastelCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            PoppyBadge(fac.department, PastelSkyContainer, DeepIndigoInk)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(fac.name, style = MaterialTheme.typography.titleMedium)
                            Text(fac.roleTitle, style = MaterialTheme.typography.bodySmall, color = PoppyIndigo)
                            Text("Cabin: ${fac.cabin} • ${fac.officeHours}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (roleMode != UserRole.GUEST) {
                            IconButton(
                                onClick = {
                                    context.startActivity(
                                        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${fac.email}"))
                                    )
                                }
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = "Email ${fac.name}", tint = PoppyIndigo)
                            }
                        } else {
                            IconButton(onClick = onOpenProfileVerify) {
                                Icon(Icons.Rounded.Lock, contentDescription = "Verify to email faculty", tint = PoppyCoral)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BusAndMessTab() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.DirectionsBus, contentDescription = null, tint = PoppyMint)
                Text("Bus Routes & Night Shuttle", style = MaterialTheme.typography.titleLarge)
            }
        }
        items(CampusStaticData.busRoutes, key = { it.routeNumber }) { bus ->
            PastelCard(containerColor = PastelMintContainer.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(bus.routeNumber, style = MaterialTheme.typography.titleSmall, color = DeepMintInk)
                    PoppyBadge(bus.statusBadge, PastelMintContainer, DeepMintInk)
                }
                Text(bus.routeName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                Text("Morning: ${bus.morningDeparture} • Return: ${bus.eveningDeparture}", style = MaterialTheme.typography.bodySmall, color = PoppyIndigo)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Stops: ${bus.stops.joinToString(" -> ")}", style = MaterialTheme.typography.bodySmall)
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = PoppyCoral)
                Text("Daily Canteen & Hostel Mess Menu", style = MaterialTheme.typography.titleLarge)
            }
        }
        items(CampusStaticData.mealMenus, key = { it.mealName }) { meal ->
            PastelCard(containerColor = PastelPeachContainer.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(meal.mealName, style = MaterialTheme.typography.titleMedium, color = DeepCoralInk)
                    Text(meal.timing, style = MaterialTheme.typography.labelMedium, color = PoppyCoral)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Starlight Canteen: ${meal.canteenSpecials.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall)
                Text("Hostel Mess: ${meal.hostelMessItems.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun OrientationTab() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.School, contentDescription = null, tint = PoppyIndigo)
                Text("Day-by-Day Induction Schedule", style = MaterialTheme.typography.titleLarge)
            }
        }
        items(CampusStaticData.orientationSchedule) { item ->
            PastelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PoppyBadge(item.dayLabel, PastelLavenderContainer, DeepIndigoInk)
                    Text(item.timeSlot, style = MaterialTheme.typography.labelMedium, color = PoppyIndigo)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(item.title, style = MaterialTheme.typography.titleMedium)
                Text("${item.speaker} • ${item.venue}", style = MaterialTheme.typography.bodySmall, color = PoppyCoral)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Tip: ${item.tip}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun CalendarTab() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = PoppyIndigo)
                Text("Academic Calendar & Fests", style = MaterialTheme.typography.titleLarge)
            }
        }
        items(CampusStaticData.academicCalendar) { ev ->
            val (bg, ink) = when (ev.category) {
                "FEST" -> PastelPeachContainer to DeepCoralInk
                "HOLIDAY" -> PastelMintContainer to DeepMintInk
                else -> PastelButterContainer to DeepAmberInk
            }
            PastelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(ev.dateLabel, style = MaterialTheme.typography.labelLarge, color = PoppyIndigo)
                    PoppyBadge(ev.category, bg, ink)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(ev.title, style = MaterialTheme.typography.titleMedium)
                Text(ev.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
