package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.CampusAnnouncement
import com.example.model.ChatMessageRecord
import com.example.model.ChecklistProgress
import com.example.model.ClubInterest
import com.example.model.LostFoundPost
import com.example.model.UnansweredBotQuery
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CampusRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun handleStreamError(error: Throwable, op: OperationType, path: String, expectedUid: String? = null) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    // --- 1. User Profile & RBAC ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user profile observation." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        isVerifiedAdminEmail: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Fresher" }.take(60)
                val defaultRole = if (isVerifiedAdminEmail) "ADMIN" else "STUDENT"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "branch" to "CSE",
                    "section" to "A",
                    "residenceType" to "HOSTELER",
                    "role" to defaultRole,
                    "verifiedStudent" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserContext(
        displayName: String,
        branch: String,
        section: String,
        residenceType: String,
        rollNumber: String?,
        verifiedStudent: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "users/$uid"
        return try {
            val safeName = displayName.trim().ifBlank { "Fresher" }.take(60)
            val cleanRoll = rollNumber?.trim()?.takeIf { it.isNotBlank() }?.take(24)
            val updates = mutableMapOf<String, Any>(
                "displayName" to safeName,
                "branch" to branch,
                "section" to section,
                "residenceType" to residenceType,
                "verifiedStudent" to verifiedStudent,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanRoll != null) {
                updates["rollNumber"] = cleanRoll
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 2. Onboarding Checklist ---

    fun observeChecklist(userId: String): Flow<List<ChecklistProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/checklist"
        emitAll(
            db.collection("users").document(uid).collection("checklist")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChecklistProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun toggleChecklistItem(
        itemKey: String,
        title: String,
        category: String,
        completed: Boolean,
        notes: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val safeKey = itemKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        val path = "users/$uid/checklist/$safeKey"
        return try {
            val docRef = db.collection("users").document(uid).collection("checklist").document(safeKey)
            val existing = docRef.get().await()
            val cleanTitle = title.trim().take(120)
            val cleanNotes = notes?.trim()?.takeIf { it.isNotBlank() }?.take(200)
            if (!existing.exists()) {
                val payload = mapOf(
                    "itemKey" to safeKey,
                    "title" to cleanTitle,
                    "category" to category,
                    "completed" to completed,
                    "notes" to cleanNotes,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to cleanTitle,
                    "category" to category,
                    "completed" to completed,
                    "notes" to cleanNotes,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 3. Chat History ---

    fun observeChatMessages(userId: String): Flow<List<ChatMessageRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/chat_messages"
        emitAll(
            db.collection("users").document(uid).collection("chat_messages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChatMessageRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun saveChatMessage(
        sender: String,
        text: String,
        quickTag: String? = null,
        escalated: Boolean = false
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "users/$uid/chat_messages"
        return try {
            val docRef = db.collection("users").document(uid).collection("chat_messages").document()
            val cleanText = text.trim().ifBlank { "..." }.take(4000)
            val cleanTag = quickTag?.trim()?.takeIf { it.isNotBlank() }?.take(60)
            val payload = mapOf(
                "sender" to sender,
                "text" to cleanText,
                "quickTag" to cleanTag,
                "escalated" to escalated,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(messageIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "users/$uid/chat_messages"
        return try {
            val col = db.collection("users").document(uid).collection("chat_messages")
            messageIds.forEach { msgId ->
                if (msgId.isNotBlank()) {
                    col.document(msgId).delete().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 4. Lost & Found Board ---

    fun observeLostFound(): Flow<List<LostFoundPost>> = flow {
        val uid = requireUserId()
        val path = "lost_found"
        emitAll(
            db.collection("lost_found")
                .whereEqualTo("visibility", "CAMPUS")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LostFoundPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createLostFoundPost(
        authorName: String,
        title: String,
        description: String,
        location: String,
        postType: String,
        contactHint: String,
        photoData: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "lost_found"
        return try {
            require(title.trim().length >= 2) { "Title must be at least 2 characters" }
            require(description.trim().length >= 2) { "Description must be at least 2 characters" }
            require(location.trim().length >= 2) { "Location must be at least 2 characters" }
            require(contactHint.trim().length >= 2) { "Contact hint must be at least 2 characters" }

            val docRef = db.collection("lost_found").document()
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to authorName.trim().ifBlank { "Fresher" }.take(60),
                "title" to title.trim().take(100),
                "description" to description.trim().take(400),
                "location" to location.trim().take(100),
                "postType" to if (postType == "FOUND") "FOUND" else "LOST",
                "status" to "OPEN",
                "contactHint" to contactHint.trim().take(80),
                "visibility" to "CAMPUS",
                "photoData" to photoData?.takeIf { it.length <= 290_000 },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveLostFoundPost(postId: String): Result<Unit> {
        requireUserId()
        val path = "lost_found/$postId"
        return try {
            db.collection("lost_found").document(postId).update(
                mapOf(
                    "status" to "RESOLVED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLostFoundPost(postId: String): Result<Unit> {
        requireUserId()
        val path = "lost_found/$postId"
        return try {
            db.collection("lost_found").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 5. Campus Announcements & Events ---

    fun observeAnnouncements(): Flow<List<CampusAnnouncement>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            db.collection("announcements")
                .whereEqualTo("visibility", "CAMPUS")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CampusAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun publishAnnouncement(
        title: String,
        body: String,
        category: String,
        targetAudience: String,
        venue: String?,
        eventTime: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "announcements"
        return try {
            require(title.trim().length >= 2) { "Title must be at least 2 characters" }
            require(body.trim().length >= 2) { "Message body must be at least 2 characters" }
            val docRef = db.collection("announcements").document()
            val payload = mapOf(
                "authorId" to uid,
                "title" to title.trim().take(120),
                "body" to body.trim().take(600),
                "category" to category,
                "targetAudience" to targetAudience,
                "visibility" to "CAMPUS",
                "venue" to venue?.trim()?.takeIf { it.isNotBlank() }?.take(100),
                "eventTime" to eventTime?.trim()?.takeIf { it.isNotBlank() }?.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 6. Club Interests ---

    fun observeMyClubInterests(userId: String): Flow<List<ClubInterest>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "club_interests"
        emitAll(
            db.collection("club_interests")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ClubInterest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun submitClubInterest(
        clubId: String,
        clubName: String,
        studentName: String,
        branch: String,
        whyJoin: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "club_interests"
        return try {
            require(whyJoin.trim().length >= 2) { "Tell us a quick line about your interest!" }
            val docRef = db.collection("club_interests").document()
            val payload = mapOf(
                "userId" to uid,
                "clubId" to clubId.take(60),
                "clubName" to clubName.take(80),
                "studentName" to studentName.trim().ifBlank { "Fresher" }.take(60),
                "branch" to branch.take(20),
                "whyJoin" to whyJoin.trim().take(300),
                "status" to "SUBMITTED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 7. Escalated / Unanswered Bot Queries & Coordinator Analytics ---

    fun observeBotQueries(userId: String, isAdmin: Boolean): Flow<List<UnansweredBotQuery>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "bot_queries"
        val query = if (isAdmin) {
            db.collection("bot_queries")
        } else {
            db.collection("bot_queries").whereEqualTo("userId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UnansweredBotQuery::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun logBotEscalation(
        question: String,
        branch: String,
        residenceType: String,
        escalationChannel: String = "MENTOR_TICKET"
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Not authenticated"))
        val path = "bot_queries"
        return try {
            require(question.trim().length >= 2) { "Question must be at least 2 characters" }
            val docRef = db.collection("bot_queries").document()
            val payload = mapOf(
                "userId" to uid,
                "question" to question.trim().take(500),
                "branch" to branch.take(20),
                "residenceType" to residenceType.take(20),
                "escalationChannel" to escalationChannel,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun replyToBotQuery(queryId: String, reply: String): Result<Unit> {
        requireUserId()
        val path = "bot_queries/$queryId"
        return try {
            require(reply.trim().isNotBlank()) { "Reply cannot be empty" }
            db.collection("bot_queries").document(queryId).update(
                mapOf(
                    "status" to "ANSWERED",
                    "adminReply" to reply.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
