package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampusAiRepository
import com.example.data.CampusRepository
import com.example.data.CampusStaticData
import com.example.model.CampusAnnouncement
import com.example.model.ChatMessageRecord
import com.example.model.ChecklistProgress
import com.example.model.ClubInterest
import com.example.model.LostFoundPost
import com.example.model.UiState
import com.example.model.UnansweredBotQuery
import com.example.model.UserProfile
import com.example.model.UserRole
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "CampusVM"
private const val STOP_TIMEOUT_MILLIS = 5000L

sealed interface AiChatState {
    data object Idle : AiChatState
    data object Thinking : AiChatState
    data class Streaming(val partialText: String) : AiChatState
    data class Error(val message: String) : AiChatState
}

data class QuickReplyAction(
    val id: String,
    val label: String,
    val prompt: String
)

class CampusViewModel(
    private val repository: CampusRepository,
    private val aiRepository: CampusAiRepository,
    val currentUserId: String,
    private val userDisplayName: String,
    val isAdminEmail: Boolean
) : ViewModel() {

    private fun <T> Flow<T>.toUiStateFlow(fallbackMessage: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.message ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("Failed to load profile")

    val checklistState: StateFlow<UiState<List<ChecklistProgress>>> =
        repository.observeChecklist(currentUserId)
            .toUiStateFlow("Failed to load checklist")

    val chatMessagesState: StateFlow<UiState<List<ChatMessageRecord>>> =
        repository.observeChatMessages(currentUserId)
            .toUiStateFlow("Failed to load chat history")

    val lostFoundState: StateFlow<UiState<List<LostFoundPost>>> =
        repository.observeLostFound()
            .toUiStateFlow("Failed to load Lost & Found")

    val announcementsState: StateFlow<UiState<List<CampusAnnouncement>>> =
        repository.observeAnnouncements()
            .toUiStateFlow("Failed to load announcements")

    val clubInterestsState: StateFlow<UiState<List<ClubInterest>>> =
        repository.observeMyClubInterests(currentUserId)
            .toUiStateFlow("Failed to load club applications")

    val botQueriesState: StateFlow<UiState<List<UnansweredBotQuery>>> =
        repository.observeBotQueries(currentUserId, isAdminEmail)
            .toUiStateFlow("Failed to load escalated queries")

    private val _aiChatState = MutableStateFlow<AiChatState>(AiChatState.Idle)
    val aiChatState: StateFlow<AiChatState> = _aiChatState.asStateFlow()

    private val _selectedQuickReplyId = MutableStateFlow<String?>(null)
    val selectedQuickReplyId: StateFlow<String?> = _selectedQuickReplyId.asStateFlow()

    private val _activeRolePreview = MutableStateFlow(
        if (isAdminEmail) UserRole.ADMIN else UserRole.STUDENT
    )
    val activeRolePreview: StateFlow<UserRole> = _activeRolePreview.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val quickReplies = listOf(
        QuickReplyAction(
            id = "timetable",
            label = "Today's Timetable",
            prompt = "Show my Today's Timetable with room codes and highlight my next upcoming class."
        ),
        QuickReplyAction(
            id = "canteen",
            label = "Canteen Menu",
            prompt = "What is on today's Starlight Canteen & Mess Menu right now?"
        ),
        QuickReplyAction(
            id = "bus",
            label = "Bus Timings",
            prompt = "Give me the latest Campus Bus Timings, routes, and night shuttle schedule."
        ),
        QuickReplyAction(
            id = "exam_cell",
            label = "Exam Cell",
            prompt = "Where is the Exam Cell, what are its office hours, and how do grading & 75% attendance work?"
        ),
        QuickReplyAction(
            id = "wifi",
            label = "Wi-Fi & ERP",
            prompt = "How do I connect to CampusNet-5G Wi-Fi and activate my college email & ERP?"
        )
    )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(userDisplayName, isAdminEmail)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun setRolePreview(role: UserRole) {
        if (role == UserRole.ADMIN && !isAdminEmail) {
            _snackbarMessage.value = "Coordinator view requires an admin account."
            return
        }
        _activeRolePreview.value = role
        _snackbarMessage.value = "Switched preview to ${role.label}"
    }

    fun currentProfileOrDefault(): UserProfile {
        val loaded = (userProfileState.value as? UiState.Success)?.data
        return loaded ?: UserProfile(
            userId = currentUserId,
            displayName = userDisplayName,
            branch = "CSE",
            section = "A",
            residenceType = "HOSTELER",
            role = if (isAdminEmail) "ADMIN" else "STUDENT",
            verifiedStudent = true
        )
    }

    fun updateProfileContext(
        displayName: String,
        branch: String,
        section: String,
        residenceType: String,
        rollNumber: String?,
        verifiedStudent: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.updateUserContext(
                displayName = displayName,
                branch = branch,
                section = section,
                residenceType = residenceType,
                rollNumber = rollNumber,
                verifiedStudent = verifiedStudent
            )
            _snackbarMessage.value = if (result.isSuccess) {
                "Updated to $branch • Sec $section ($residenceType)!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not update profile."
            }
        }
    }

    fun sendQuickReply(action: QuickReplyAction) {
        _selectedQuickReplyId.value = action.id
        sendChatPrompt(prompt = action.prompt, quickTag = action.label)
    }

    fun sendChatPrompt(prompt: String, quickTag: String? = null) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return
        if (_aiChatState.value is AiChatState.Thinking || _aiChatState.value is AiChatState.Streaming) {
            return
        }

        val profile = currentProfileOrDefault()
        val history = (chatMessagesState.value as? UiState.Success)?.data.orEmpty()

        viewModelScope.launch {
            _aiChatState.value = AiChatState.Thinking
            val userSave = repository.saveChatMessage(
                sender = "USER",
                text = trimmed,
                quickTag = quickTag
            )
            if (userSave.isFailure) {
                Log.w(TAG, "Failed to persist user chat turn", userSave.exceptionOrNull())
            }

            try {
                val reply = aiRepository.streamChatReply(
                    profile = profile,
                    historyRecords = history,
                    userPrompt = trimmed,
                    onChunk = { partial ->
                        _aiChatState.value = AiChatState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    repository.saveChatMessage(
                        sender = "BOT",
                        text = reply,
                        quickTag = quickTag
                    )
                    _aiChatState.value = AiChatState.Idle
                } else {
                    _aiChatState.value = AiChatState.Error("CampusBuddy returned an empty reply. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out after failover", e)
                _aiChatState.value = AiChatState.Error("CampusBuddy took too long to reply. Try a quick chip or escalate to a mentor.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat error", e)
                _aiChatState.value = AiChatState.Error(e.localizedMessage ?: "Couldn't reach CampusBuddy AI right now.")
            }
        }
    }

    fun dismissAiError() {
        _aiChatState.value = AiChatState.Idle
    }

    fun clearChat() {
        val messages = (chatMessagesState.value as? UiState.Success)?.data.orEmpty()
        if (messages.isEmpty()) return
        viewModelScope.launch {
            val result = repository.clearChatHistory(messages.map { it.id })
            if (result.isSuccess) {
                _selectedQuickReplyId.value = null
                _snackbarMessage.value = "Started a fresh chat!"
            }
        }
    }

    fun escalateToMentor(question: String, channel: String) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            val result = repository.logBotEscalation(
                question = question,
                branch = profile.branch,
                residenceType = profile.residenceType,
                escalationChannel = channel
            )
            if (result.isSuccess) {
                repository.saveChatMessage(
                    sender = "BOT",
                    text = "Ticket sent to Senior Mentors & Admin Desk! Question logged: \"${question.take(120)}\". You can also check Coordinator replies anytime.",
                    quickTag = "Mentor Escalation",
                    escalated = true
                )
                _snackbarMessage.value = "Senior Mentor ticket submitted!"
            } else {
                _snackbarMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to submit ticket."
            }
        }
    }

    fun toggleChecklist(itemKey: String, title: String, category: String, completed: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleChecklistItem(itemKey, title, category, completed)
            if (result.isFailure) {
                _snackbarMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Failed to update checklist."
            }
        }
    }

    fun submitLostFound(
        title: String,
        description: String,
        location: String,
        postType: String,
        contactHint: String,
        photoData: String?
    ) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            val result = repository.createLostFoundPost(
                authorName = profile.displayName,
                title = title,
                description = description,
                location = location,
                postType = postType,
                contactHint = contactHint,
                photoData = photoData
            )
            _snackbarMessage.value = if (result.isSuccess) {
                "Posted to Campus Lost & Found!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not publish post."
            }
        }
    }

    fun resolveLostFound(postId: String) {
        viewModelScope.launch {
            val result = repository.resolveLostFoundPost(postId)
            _snackbarMessage.value = if (result.isSuccess) "Marked as resolved!" else "Couldn't update post."
        }
    }

    fun deleteLostFound(postId: String) {
        viewModelScope.launch {
            val result = repository.deleteLostFoundPost(postId)
            _snackbarMessage.value = if (result.isSuccess) "Removed post." else "Couldn't delete post."
        }
    }

    fun submitClubInterest(clubId: String, clubName: String, whyJoin: String) {
        val profile = currentProfileOrDefault()
        viewModelScope.launch {
            val result = repository.submitClubInterest(
                clubId = clubId,
                clubName = clubName,
                studentName = profile.displayName,
                branch = profile.branch,
                whyJoin = whyJoin
            )
            _snackbarMessage.value = if (result.isSuccess) {
                "Interest sent to $clubName!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Could not submit form."
            }
        }
    }

    fun publishAnnouncement(
        title: String,
        body: String,
        category: String,
        targetAudience: String,
        venue: String?,
        eventTime: String?
    ) {
        viewModelScope.launch {
            val result = repository.publishAnnouncement(title, body, category, targetAudience, venue, eventTime)
            _snackbarMessage.value = if (result.isSuccess) {
                "Campus announcement published live!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Admin privileges required."
            }
        }
    }

    fun replyToEscalatedQuery(queryId: String, reply: String) {
        viewModelScope.launch {
            val result = repository.replyToBotQuery(queryId, reply)
            _snackbarMessage.value = if (result.isSuccess) {
                "Reply sent to student!"
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Failed to reply."
            }
        }
    }
}
