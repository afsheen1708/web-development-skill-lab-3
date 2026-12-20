package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.CampusAiRepository
import com.example.data.CampusRepository
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOut
import com.example.model.UiState
import com.example.ui.components.CuteBotIcon
import com.example.ui.components.CuteChecklistIcon
import com.example.ui.components.CuteClubsIcon
import com.example.ui.components.CuteMapPinIcon
import com.example.ui.components.CuteSafetyHeartIcon
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.ProfileContextSheet
import com.example.ui.screens.SafetySosSheet
import com.example.ui.theme.CampusBuddyTheme
import com.example.ui.theme.DeepCoralInk
import com.example.ui.theme.DeepIndigoInk
import com.example.ui.theme.PastelLavenderContainer
import com.example.ui.theme.PastelPeachContainer
import com.example.ui.theme.PoppyIndigo
import com.example.ui.viewmodel.CampusViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

const val ROUTE_CHAT = "chat"
const val ROUTE_EXPLORE = "explore"
const val ROUTE_GUIDE = "guide"
const val ROUTE_COMMUNITY = "community"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            CampusBuddyTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: "Fresher"
        val isAdminEmail = user.email == "afsheenmd200@gmail.com" && user.isEmailVerified

        key(uid) {
            val viewModel: CampusViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        CampusViewModel(
                            repository = CampusRepository(db, auth),
                            aiRepository = CampusAiRepository(),
                            currentUserId = uid,
                            userDisplayName = displayName,
                            isAdminEmail = isAdminEmail
                        )
                    }
                }
            )
            MainCampusScaffold(
                viewModel = viewModel,
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

private data class NavDestination(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainCampusScaffold(
    viewModel: CampusViewModel,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    var selectedNavIndex by remember { mutableIntStateOf(0) }
    var showSosSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val checklistState by viewModel.checklistState.collectAsStateWithLifecycle()
    val chatMessagesState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val lostFoundState by viewModel.lostFoundState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val clubInterestsState by viewModel.clubInterestsState.collectAsStateWithLifecycle()
    val botQueriesState by viewModel.botQueriesState.collectAsStateWithLifecycle()
    val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()
    val selectedQuickReplyId by viewModel.selectedQuickReplyId.collectAsStateWithLifecycle()
    val activeRoleMode by viewModel.activeRolePreview.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data ?: viewModel.currentProfileOrDefault()

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val destinations = remember {
        listOf(
            NavDestination(ROUTE_CHAT, "Ask Bot") { CuteBotIcon(size = 24.dp) },
            NavDestination(ROUTE_EXPLORE, "Explore") { CuteMapPinIcon(size = 24.dp) },
            NavDestination(ROUTE_GUIDE, "Guide") { CuteChecklistIcon(size = 24.dp) },
            NavDestination(ROUTE_COMMUNITY, "Life") { CuteClubsIcon(size = 24.dp) }
        )
    }

    BackHandler(enabled = selectedNavIndex != 0) {
        selectedNavIndex = 0
        navController.navigate(ROUTE_CHAT) {
            popUpTo(ROUTE_CHAT) { inclusive = true }
            launchSingleTop = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.background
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
                                .testTag("sos_hub_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CuteSafetyHeartIcon(size = 20.dp)
                                Text(
                                    text = "SOS",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepCoralInk
                                )
                            }
                        }
                    },
                    title = {
                        Text(
                            text = "CampusBuddy",
                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                            color = PoppyIndigo
                        )
                    },
                    actions = {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = PastelLavenderContainer,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showProfileSheet = true }
                                .testTag("profile_context_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${profile.branch}-${profile.section}",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
                                    color = DeepIndigoInk
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        destinations.forEachIndexed { index, dest ->
                            NavigationBarItem(
                                selected = selectedNavIndex == index,
                                onClick = {
                                    selectedNavIndex = index
                                    navController.navigate(dest.route) {
                                        popUpTo(ROUTE_CHAT) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = dest.icon,
                                label = { Text(dest.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = PastelLavenderContainer
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        destinations.forEachIndexed { index, dest ->
                            NavigationRailItem(
                                selected = selectedNavIndex == index,
                                onClick = {
                                    selectedNavIndex = index
                                    navController.navigate(dest.route) {
                                        popUpTo(ROUTE_CHAT) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = dest.icon,
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_CHAT
                    ) {
                        composable(ROUTE_CHAT) {
                            ChatScreen(
                                profile = profile,
                                chatMessagesState = chatMessagesState,
                                aiChatState = aiChatState,
                                quickReplies = viewModel.quickReplies,
                                selectedQuickReplyId = selectedQuickReplyId,
                                onQuickReplyClick = viewModel::sendQuickReply,
                                onSendPrompt = { prompt -> viewModel.sendChatPrompt(prompt) },
                                onClearChat = viewModel::clearChat,
                                onDismissError = viewModel::dismissAiError,
                                onEscalateToMentor = viewModel::escalateToMentor,
                                onOpenContextEditor = { showProfileSheet = true }
                            )
                        }
                        composable(ROUTE_EXPLORE) {
                            ExploreScreen()
                        }
                        composable(ROUTE_GUIDE) {
                            GuideScreen(
                                profile = profile,
                                roleMode = activeRoleMode,
                                checklistState = checklistState,
                                onToggleChecklist = viewModel::toggleChecklist,
                                onOpenProfileVerify = { showProfileSheet = true }
                            )
                        }
                        composable(ROUTE_COMMUNITY) {
                            CommunityScreen(
                                currentUserId = viewModel.currentUserId,
                                roleMode = activeRoleMode,
                                isRealAdmin = viewModel.isAdminEmail,
                                announcementsState = announcementsState,
                                lostFoundState = lostFoundState,
                                clubInterestsState = clubInterestsState,
                                botQueriesState = botQueriesState,
                                onPostLostFound = viewModel::submitLostFound,
                                onResolveLostFound = viewModel::resolveLostFound,
                                onDeleteLostFound = viewModel::deleteLostFound,
                                onSubmitClubInterest = viewModel::submitClubInterest,
                                onPublishAnnouncement = viewModel::publishAnnouncement,
                                onReplyBotQuery = viewModel::replyToEscalatedQuery,
                                onOpenProfileVerify = { showProfileSheet = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSosSheet) {
        SafetySosSheet(onDismiss = { showSosSheet = false })
    }

    if (showProfileSheet) {
        ProfileContextSheet(
            profile = profile,
            activeRoleMode = activeRoleMode,
            isAdminAccount = viewModel.isAdminEmail,
            onSaveProfile = viewModel::updateProfileContext,
            onSelectRoleMode = viewModel::setRolePreview,
            onSignOut = onSignOut,
            onDismiss = { showProfileSheet = false }
        )
    }
}
