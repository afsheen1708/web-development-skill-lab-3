package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CampusStaticData
import com.example.model.CampusAnnouncement
import com.example.model.CampusClub
import com.example.model.ClubInterest
import com.example.model.LostFoundPost
import com.example.model.UiState
import com.example.model.UnansweredBotQuery
import com.example.model.UserRole
import com.example.ui.components.CuteClubsIcon
import com.example.ui.components.PastelCard
import com.example.ui.components.PoppyBadge
import com.example.ui.theme.DeepCoralInk
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.DeepMintInk
import com.example.ui.theme.DeepPinkInk
import com.example.ui.theme.PastelLavenderContainer
import com.example.ui.theme.PastelMintContainer
import com.example.ui.theme.PastelPeachContainer
import com.example.ui.theme.PastelPinkContainer
import com.example.ui.theme.PastelSkyContainer
import com.example.ui.theme.PoppyCoral
import com.example.ui.theme.PoppyIndigo
import com.example.ui.theme.PoppyMint
import java.io.ByteArrayOutputStream

@Composable
fun CommunityScreen(
    currentUserId: String,
    roleMode: UserRole,
    isRealAdmin: Boolean,
    announcementsState: UiState<List<CampusAnnouncement>>,
    lostFoundState: UiState<List<LostFoundPost>>,
    clubInterestsState: UiState<List<ClubInterest>>,
    botQueriesState: UiState<List<UnansweredBotQuery>>,
    onPostLostFound: (String, String, String, String, String, String?) -> Unit,
    onResolveLostFound: (String) -> Unit,
    onDeleteLostFound: (String) -> Unit,
    onSubmitClubInterest: (String, String, String) -> Unit,
    onPublishAnnouncement: (String, String, String, String, String?, String?) -> Unit,
    onReplyBotQuery: (String, String) -> Unit,
    onOpenProfileVerify: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showAdminTab = isRealAdmin && roleMode == UserRole.ADMIN
    val tabs = if (showAdminTab) listOf("Notices", "Clubs", "Lost & Found", "Admin") else listOf("Notices", "Clubs", "Lost & Found")
    var selectedTab by remember(showAdminTab) { mutableIntStateOf(0) }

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
                    CuteClubsIcon(size = 28.dp)
                    Text("Campus Life & Feed", style = MaterialTheme.typography.headlineSmall)
                }
                PoppyBadge(roleMode.label, PastelPinkContainer, DeepPinkInk)
            }
            Spacer(modifier = Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        shape = SegmentedButtonDefaults.itemShape(index, tabs.size),
                        modifier = Modifier.testTag("community_tab_$index")
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }
        }

        AnimatedContent(targetState = selectedTab, label = "community_tab_anim") { tab ->
            when (tab) {
                0 -> AnnouncementsTab(
                    canPublish = showAdminTab,
                    announcementsState = announcementsState,
                    onPublish = onPublishAnnouncement
                )
                1 -> ClubsTab(
                    roleMode = roleMode,
                    clubInterestsState = clubInterestsState,
                    onApply = onSubmitClubInterest,
                    onOpenProfileVerify = onOpenProfileVerify
                )
                2 -> LostAndFoundTab(
                    currentUserId = currentUserId,
                    isAdminMod = showAdminTab,
                    lostFoundState = lostFoundState,
                    onPost = onPostLostFound,
                    onResolve = onResolveLostFound,
                    onDelete = onDeleteLostFound
                )
                else -> AdminCoordinatorTab(
                    botQueriesState = botQueriesState,
                    onReply = onReplyBotQuery
                )
            }
        }
    }
}

@Composable
private fun AnnouncementsTab(
    canPublish: Boolean,
    announcementsState: UiState<List<CampusAnnouncement>>,
    onPublish: (String, String, String, String, String?, String?) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    val remote = (announcementsState as? UiState.Success)?.data.orEmpty()
    val feed = remember(remote) {
        if (remote.isEmpty()) CampusStaticData.defaultAnnouncements else remote
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (canPublish) {
            item {
                Button(
                    onClick = { showCreate = true },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publish Live Announcement")
                }
            }
        }

        items(feed, key = { it.id }) { notice ->
            PastelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PoppyBadge(notice.category, PastelLavenderContainer, DeepIndigoInk)
                    PoppyBadge(notice.targetAudience, PastelMintContainer, DeepMintInk)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(notice.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(notice.body, style = MaterialTheme.typography.bodySmall)
                if (!notice.venue.isNullOrBlank() || !notice.eventTime.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        listOfNotNull(notice.venue, notice.eventTime).joinToString(" • "),
                        style = MaterialTheme.typography.labelMedium,
                        color = PoppyIndigo
                    )
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var venue by remember { mutableStateOf("") }
        var eventTime by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("EVENT") }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Post Live Campus Notice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Announcement body") }, minLines = 2)
                    OutlinedTextField(value = venue, onValueChange = { venue = it }, label = { Text("Venue (optional)") }, singleLine = true)
                    OutlinedTextField(value = eventTime, onValueChange = { eventTime = it }, label = { Text("Time (optional)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("EVENT", "EXAM", "BUS", "URGENT").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.trim().length >= 2 && body.trim().length >= 2) {
                        onPublish(title, body, category, "ALL", venue.ifBlank { null }, eventTime.ifBlank { null })
                        showCreate = false
                    }
                }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ClubsTab(
    roleMode: UserRole,
    clubInterestsState: UiState<List<ClubInterest>>,
    onApply: (String, String, String) -> Unit,
    onOpenProfileVerify: () -> Unit
) {
    val myInterests = (clubInterestsState as? UiState.Success)?.data.orEmpty().map { it.clubId }.toSet()
    var applyingClub by remember { mutableStateOf<CampusClub?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(CampusStaticData.campusClubs, key = { it.id }) { club ->
            val applied = club.id in myInterests
            PastelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PoppyBadge(club.category.uppercase(), PastelPinkContainer, DeepPinkInk)
                    Text(club.deadline, style = MaterialTheme.typography.labelMedium, color = PoppyCoral)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(club.name, style = MaterialTheme.typography.titleMedium)
                Text(club.tagline, style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Lead: ${club.leadName} • ${club.meetingSpot}", style = MaterialTheme.typography.bodySmall, color = PoppyIndigo)
                Text("Handle: ${club.socialHandle}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))
                if (applied) {
                    PoppyBadge("INTEREST SUBMITTED", PastelMintContainer, DeepMintInk)
                } else {
                    Button(
                        onClick = {
                            if (roleMode == UserRole.GUEST) onOpenProfileVerify()
                            else applyingClub = club
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PoppyIndigo),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (roleMode == UserRole.GUEST) "Verify Student to Join" else "Join / Audition")
                    }
                }
            }
        }
    }

    if (applyingClub != null) {
        var whyJoin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { applyingClub = null },
            title = { Text("Join ${applyingClub?.name}") },
            text = {
                OutlinedTextField(
                    value = whyJoin,
                    onValueChange = { whyJoin = it },
                    label = { Text("Tell the club lead why you'd love to join") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val c = applyingClub ?: return@Button
                    if (whyJoin.trim().length >= 2) {
                        onApply(c.id, c.name, whyJoin)
                        applyingClub = null
                    }
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { applyingClub = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun LostAndFoundTab(
    currentUserId: String,
    isAdminMod: Boolean,
    lostFoundState: UiState<List<LostFoundPost>>,
    onPost: (String, String, String, String, String, String?) -> Unit,
    onResolve: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    val posts = (lostFoundState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = { showCreate = true },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PoppyCoral),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("new_lost_found_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Report Lost or Found Item")
            }
        }

        if (posts.isEmpty()) {
            item {
                PastelCard(containerColor = PastelLavenderContainer.copy(alpha = 0.5f)) {
                    Text("All clear on campus!", style = MaterialTheme.typography.titleMedium, color = DeepIndigoInk)
                    Text("No active Lost & Found reports yet. Found a bottle, ID card, or charger? Post it above!", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        items(posts, key = { it.id }) { post ->
            val bitmap = remember(post.photoData) {
                post.photoData?.let { decodeBase64Bitmap(it) }
            }
            PastelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PoppyBadge(
                            post.postType,
                            if (post.postType == "FOUND") PastelMintContainer else PastelPeachContainer,
                            if (post.postType == "FOUND") DeepMintInk else DeepCoralInk
                        )
                        PoppyBadge(
                            post.status,
                            if (post.status == "RESOLVED") PastelLavenderContainer else PastelMintContainer,
                            DeepIndigoInk
                        )
                    }
                    Text("By ${post.authorName}", style = MaterialTheme.typography.labelSmall)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(post.title, style = MaterialTheme.typography.titleMedium)
                Text(post.description, style = MaterialTheme.typography.bodySmall)
                Text("Location: ${post.location} • Contact: ${post.contactHint}", style = MaterialTheme.typography.labelMedium, color = PoppyIndigo)

                if (bitmap != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Photo of ${post.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                if (post.authorId == currentUserId || isAdminMod) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (post.status == "OPEN") {
                            TextButton(onClick = { onResolve(post.id) }) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = PoppyMint, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mark Resolved", color = PoppyMint)
                            }
                        }
                        IconButton(onClick = { onDelete(post.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete post", tint = PoppyCoral)
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        val context = LocalContext.current
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var location by remember { mutableStateOf("") }
        var contact by remember { mutableStateOf("Library Desk / Helpdesk") }
        var postType by remember { mutableStateOf("FOUND") }
        var photoBase64 by remember { mutableStateOf<String?>(null) }

        val photoPicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->
            if (uri != null) {
                photoBase64 = encodeUriThumbnail(context, uri)
            }
        }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("New Lost & Found Post") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = postType == "FOUND", onClick = { postType = "FOUND" }, label = { Text("Found Item") })
                        FilterChip(selected = postType == "LOST", onClick = { postType = "LOST" }, label = { Text("Lost Item") })
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Item name (e.g. Blue Flask)") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") }, minLines = 2)
                    OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location (e.g. CS-304)") }, singleLine = true)
                    OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Pickup / Contact note") }, singleLine = true)
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (photoBase64 == null) "Attach Photo (Photo Picker)" else "Photo Attached!")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.trim().length >= 2 && desc.trim().length >= 2 && location.trim().length >= 2) {
                        onPost(title, desc, location, postType, contact, photoBase64)
                        showCreate = false
                    }
                }) { Text("Post") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminCoordinatorTab(
    botQueriesState: UiState<List<UnansweredBotQuery>>,
    onReply: (String, String) -> Unit
) {
    val queries = (botQueriesState as? UiState.Success)?.data.orEmpty()
    val openCount = queries.count { it.status == "OPEN" }
    var replyingTo by remember { mutableStateOf<UnansweredBotQuery?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PastelCard(containerColor = PastelLavenderContainer) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Analytics, contentDescription = null, tint = PoppyIndigo)
                    Column {
                        Text("Coordinator Bot Analytics", style = MaterialTheme.typography.titleMedium, color = DeepIndigoInk)
                        Text("${queries.size} escalated/unanswered queries • $openCount awaiting reply", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        items(queries, key = { it.id }) { q ->
            PastelCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    PoppyBadge("${q.branch} • ${q.residenceType}", PastelSkyContainer, DeepIndigoInk)
                    PoppyBadge(
                        q.status,
                        if (q.status == "ANSWERED") PastelMintContainer else PastelPeachContainer,
                        if (q.status == "ANSWERED") DeepMintInk else DeepCoralInk
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(q.question, style = MaterialTheme.typography.titleSmall)
                if (!q.adminReply.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Reply: ${q.adminReply}", style = MaterialTheme.typography.bodySmall, color = PoppyMint)
                } else {
                    TextButton(onClick = { replyingTo = q }) {
                        Icon(Icons.Rounded.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Send Coordinator Reply")
                    }
                }
            }
        }
    }

    if (replyingTo != null) {
        var reply by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { replyingTo = null },
            title = { Text("Reply to Student Query") },
            text = {
                OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Official response") }, minLines = 2)
            },
            confirmButton = {
                Button(onClick = {
                    val target = replyingTo ?: return@Button
                    if (reply.isNotBlank()) {
                        onReply(target.id, reply)
                        replyingTo = null
                    }
                }) { Text("Send") }
            },
            dismissButton = { TextButton(onClick = { replyingTo = null }) { Text("Cancel") } }
        )
    }
}

private fun encodeUriThumbnail(context: android.content.Context, uri: Uri): String? {
    return try {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
        val maxDim = 480
        val ratio = minOf(maxDim.toFloat() / decoded.width, maxDim.toFloat() / decoded.height, 1f)
        val scaled = Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * ratio).toInt().coerceAtLeast(1),
            (decoded.height * ratio).toInt().coerceAtLeast(1),
            true
        )
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 70, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    } catch (_: Exception) {
        null
    }
}

private fun decodeBase64Bitmap(encoded: String): Bitmap? {
    return try {
        val bytes = Base64.decode(encoded, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}
