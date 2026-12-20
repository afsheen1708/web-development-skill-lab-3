package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampusStaticData
import com.example.model.CampusMapPin
import com.example.model.MapPinCategory
import com.example.ui.components.CuteMapPinIcon
import com.example.ui.components.PastelCard
import com.example.ui.components.PoppyBadge
import com.example.ui.theme.ButtercreamYellow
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
import com.example.ui.theme.SkyBlue

@Composable
fun ExploreScreen(modifier: Modifier = Modifier) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf("Campus Map", "Room Finder", "QR Wayfinder")

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CuteMapPinIcon(size = 28.dp)
                    Text("Campus Explorer", style = MaterialTheme.typography.headlineSmall)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PastelMintContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.OfflineBolt, contentDescription = null, tint = DeepMintInk, modifier = Modifier.size(14.dp))
                        Text("Offline Cached", style = MaterialTheme.typography.labelSmall, color = DeepMintInk)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                subTabs.forEachIndexed { index, title ->
                    SegmentedButton(
                        selected = selectedSubTab == index,
                        onClick = { selectedSubTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index, subTabs.size),
                        modifier = Modifier.testTag("explore_tab_$index")
                    ) {
                        Text(title, maxLines = 1)
                    }
                }
            }
        }

        AnimatedContent(targetState = selectedSubTab, label = "explore_subtab") { tab ->
            when (tab) {
                0 -> CampusMapTab()
                1 -> RoomFinderTab()
                else -> QrWayfinderTab()
            }
        }
    }
}

@Composable
private fun CampusMapTab() {
    var selectedCategory by remember { mutableStateOf<MapPinCategory?>(null) }
    var selectedPin by remember { mutableStateOf(CampusStaticData.mapPins.first()) }

    val filteredPins = remember(selectedCategory) {
        if (selectedCategory == null) CampusStaticData.mapPins
        else CampusStaticData.mapPins.filter { it.category == selectedCategory }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Image(
                painter = painterResource(id = R.drawable.img_campus_hero),
                contentDescription = "Sunny whimsical university campus illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Spots") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PastelLavenderContainer)
                    )
                }
                items(MapPinCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PastelPeachContainer)
                    )
                }
            }
        }

        item {
            InteractivePastelMapCanvas(
                pins = filteredPins,
                selectedPinId = selectedPin.id,
                onPinSelected = { selectedPin = it }
            )
        }

        item {
            PastelCard(
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = pinColor(selectedPin.category).copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        PoppyBadge(
                            text = selectedPin.category.label.uppercase(),
                            containerColor = pinBg(selectedPin.category),
                            contentColor = DeepIndigoInk
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(selectedPin.name, style = MaterialTheme.typography.titleLarge)
                        Text(selectedPin.hours, style = MaterialTheme.typography.labelMedium, color = PoppyIndigo)
                    }
                    Surface(
                        shape = CircleShape,
                        color = pinBg(selectedPin.category),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(selectedPin.shortCode, style = MaterialTheme.typography.labelLarge, color = DeepIndigoInk)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(selectedPin.summary, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Floors", style = MaterialTheme.typography.titleSmall)
                selectedPin.floors.forEach { floor ->
                    Text("• $floor", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(selectedPin.amenities) { amenity ->
                        PoppyBadge(
                            text = amenity,
                            containerColor = PastelMintContainer,
                            contentColor = DeepMintInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractivePastelMapCanvas(
    pins: List<CampusMapPin>,
    selectedPinId: String,
    onPinSelected: (CampusMapPin) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = PastelMintContainer.copy(alpha = 0.55f),
        border = BorderStroke(2.dp, PoppyMint.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(270.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val mapW = maxWidth
            val mapH = maxHeight

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // Soft quad lawn circle
                drawCircle(
                    color = Color(0xFFC5F4DF),
                    radius = w * 0.22f,
                    center = Offset(w * 0.50f, h * 0.46f)
                )
                // Winding campus pathways
                val path1 = Path().apply {
                    moveTo(w * 0.15f, h * 0.72f)
                    quadraticTo(w * 0.42f, h * 0.48f, w * 0.80f, h * 0.25f)
                }
                val path2 = Path().apply {
                    moveTo(w * 0.24f, h * 0.25f)
                    quadraticTo(w * 0.52f, h * 0.55f, w * 0.78f, h * 0.78f)
                }
                val dash = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                drawPath(path1, color = Color.White, style = Stroke(width = 16f, cap = StrokeCap.Round))
                drawPath(path2, color = Color.White, style = Stroke(width = 14f, cap = StrokeCap.Round))
                drawPath(path1, color = PoppyIndigo.copy(alpha = 0.25f), style = Stroke(width = 4f, pathEffect = dash))
            }

            pins.forEach { pin ->
                val isSelected = pin.id == selectedPinId
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.18f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "pin_scale_${pin.id}"
                )
                val xDp = mapW * pin.mapX - 24.dp
                val yDp = mapH * pin.mapY - 24.dp

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) pinColor(pin.category) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, pinColor(pin.category)),
                    shadowElevation = if (isSelected) 6.dp else 2.dp,
                    modifier = Modifier
                        .offset(x = xDp, y = yDp)
                        .scale(scale)
                        .size(48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onPinSelected(pin) }
                        .testTag("map_pin_${pin.id}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = pin.name,
                            tint = if (isSelected) Color.White else pinColor(pin.category),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = pin.shortCode,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else DeepIndigoInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomFinderTab() {
    var query by remember { mutableStateOf("") }
    val filteredRooms = remember(query) {
        if (query.isBlank()) CampusStaticData.rooms
        else CampusStaticData.rooms.filter {
            it.code.contains(query, ignoreCase = true) ||
                it.name.contains(query, ignoreCase = true) ||
                it.building.contains(query, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Enter room code (e.g. CS-304, EXM-105)") },
            singleLine = true,
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PoppyIndigo,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("room_search_input")
        )
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredRooms, key = { it.code }) { room ->
                PastelCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PastelLavenderContainer,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MeetingRoom, contentDescription = null, tint = PoppyIndigo)
                                }
                            }
                            Column {
                                Text("${room.code} • ${room.name}", style = MaterialTheme.typography.titleSmall)
                                Text("${room.building} • ${room.floor}", style = MaterialTheme.typography.bodySmall, color = PoppyIndigo)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = PoppyMint, modifier = Modifier.size(18.dp))
                        Text(room.directions, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun QrWayfinderTab() {
    var selectedQr by remember { mutableStateOf(CampusStaticData.qrWaypoints.first()) }
    var targetRoom by remember { mutableStateOf("CS-304") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PastelCard(containerColor = PastelSkyContainer.copy(alpha = 0.7f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(32.dp))
                    Column {
                        Text("GPS-Free Indoor QR Wayfinding", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tap the wall QR checkpoint closest to you, then pick your destination room.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            Text("1. Nearest Wall QR Tag", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CampusStaticData.qrWaypoints) { wp ->
                    FilterChip(
                        selected = selectedQr.qrCode == wp.qrCode,
                        onClick = {
                            selectedQr = wp
                            if (targetRoom !in wp.routes) {
                                targetRoom = wp.routes.keys.first()
                            }
                        },
                        leadingIcon = { Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(wp.qrCode) }
                    )
                }
            }
        }

        item {
            PastelCard {
                Text("You are at: ${selectedQr.spotName}", style = MaterialTheme.typography.titleMedium, color = PoppyIndigo)
                Text("${selectedQr.building} • ${selectedQr.floor}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Landmark: ${selectedQr.nearbyStairs}", style = MaterialTheme.typography.bodySmall, color = PoppyMint)
                Spacer(modifier = Modifier.height(12.dp))
                Text("2. Select Destination Room", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectedQr.routes.keys.toList()) { code ->
                        FilterChip(
                            selected = targetRoom == code,
                            onClick = { targetRoom = code },
                            label = { Text(code) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PastelPeachContainer)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PastelMintContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.DirectionsWalk, contentDescription = null, tint = DeepMintInk)
                        Text(
                            text = selectedQr.routes[targetRoom] ?: "Follow hallway signs to $targetRoom.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepMintInk
                        )
                    }
                }
            }
        }
    }
}

private fun pinColor(category: MapPinCategory): Color = when (category) {
    MapPinCategory.ACADEMIC -> PoppyIndigo
    MapPinCategory.LAB -> SkyBlue
    MapPinCategory.HOSTEL -> PoppyCoral
    MapPinCategory.FOOD -> Color(0xFFD98A00)
    MapPinCategory.AMENITY -> PoppyMint
    MapPinCategory.AUDITORIUM -> Color(0xFFF45B9E)
}

private fun pinBg(category: MapPinCategory): Color = when (category) {
    MapPinCategory.ACADEMIC -> PastelLavenderContainer
    MapPinCategory.LAB -> PastelSkyContainer
    MapPinCategory.HOSTEL -> PastelPeachContainer
    MapPinCategory.FOOD -> PastelButterContainer
    MapPinCategory.AMENITY -> PastelMintContainer
    MapPinCategory.AUDITORIUM -> Color(0xFFFFE1EF)
}
