package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class Branch(val code: String, val label: String) {
    CSE("CSE", "Computer Science & Engg"),
    AI_DS("AI_DS", "AI & Data Science"),
    ECE("ECE", "Electronics & Comm"),
    MECH("MECH", "Mechanical Engg"),
    CIVIL("CIVIL", "Civil Engg");

    companion object {
        fun fromCode(raw: String): Branch =
            entries.firstOrNull { it.code == raw } ?: CSE
    }
}

enum class ResidenceType(val code: String, val label: String) {
    HOSTELER("HOSTELER", "Hosteler"),
    DAY_SCHOLAR("DAY_SCHOLAR", "Day Scholar");

    companion object {
        fun fromCode(raw: String): ResidenceType =
            entries.firstOrNull { it.code == raw } ?: HOSTELER
    }
}

enum class UserRole(val code: String, val label: String) {
    GUEST("GUEST", "Guest Preview"),
    STUDENT("STUDENT", "Verified Student"),
    ADMIN("ADMIN", "Admin Coordinator");

    companion object {
        fun fromCode(raw: String): UserRole =
            entries.firstOrNull { it.code == raw } ?: STUDENT
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Fresher",
    val branch: String = "CSE",
    val section: String = "A",
    val residenceType: String = "HOSTELER",
    val role: String = "STUDENT",
    val verifiedStudent: Boolean = false,
    val rollNumber: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChecklistProgress(
    @DocumentId val id: String = "",
    val itemKey: String = "",
    val title: String = "",
    val category: String = "ADMISSION",
    val completed: Boolean = false,
    val notes: String? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageRecord(
    @DocumentId val id: String = "",
    val sender: String = "BOT",
    val text: String = "",
    val quickTag: String? = null,
    val escalated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LostFoundPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val postType: String = "LOST",
    val status: String = "OPEN",
    val contactHint: String = "",
    val visibility: String = "CAMPUS",
    val photoData: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CampusAnnouncement(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "EVENT",
    val targetAudience: String = "ALL",
    val visibility: String = "CAMPUS",
    val venue: String? = null,
    val eventTime: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClubInterest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val clubId: String = "",
    val clubName: String = "",
    val studentName: String = "",
    val branch: String = "CSE",
    val whyJoin: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UnansweredBotQuery(
    @DocumentId val id: String = "",
    val userId: String = "",
    val question: String = "",
    val branch: String = "CSE",
    val residenceType: String = "HOSTELER",
    val escalationChannel: String = "MENTOR_TICKET",
    val status: String = "OPEN",
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Offline-cached Campus Directory & Academic Domain Models

enum class MapPinCategory(val label: String) {
    ACADEMIC("Academic"),
    LAB("Labs"),
    HOSTEL("Hostels"),
    FOOD("Canteen & Mess"),
    AMENITY("ATM / Med / Park"),
    AUDITORIUM("Auditorium")
}

data class CampusMapPin(
    val id: String,
    val name: String,
    val shortCode: String,
    val category: MapPinCategory,
    val mapX: Float, // 0f..1f
    val mapY: Float, // 0f..1f
    val hours: String,
    val summary: String,
    val floors: List<String>,
    val amenities: List<String>
)

data class RoomLocation(
    val code: String,
    val name: String,
    val building: String,
    val floor: String,
    val roomType: String,
    val directions: String
)

data class QrWaypoint(
    val qrCode: String,
    val spotName: String,
    val building: String,
    val floor: String,
    val nearbyStairs: String,
    val routes: Map<String, String>
)

data class ChecklistTemplate(
    val key: String,
    val title: String,
    val category: String,
    val subtitle: String,
    val officeLocation: String,
    val hostelerOnly: Boolean = false,
    val dayScholarOnly: Boolean = false
)

data class OrientationSession(
    val dayLabel: String,
    val timeSlot: String,
    val title: String,
    val speaker: String,
    val venue: String,
    val tip: String
)

data class FirstDayGuideTopic(
    val id: String,
    val title: String,
    val badge: String,
    val summary: String,
    val bullets: List<String>
)

data class TimetableSlot(
    val timeRange: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val subject: String,
    val roomCode: String,
    val faculty: String,
    val slotType: String
)

data class FacultyMember(
    val id: String,
    val name: String,
    val roleTitle: String,
    val department: String,
    val cabin: String,
    val officeHours: String,
    val email: String
)

data class BusRouteInfo(
    val routeNumber: String,
    val routeName: String,
    val statusBadge: String,
    val morningDeparture: String,
    val eveningDeparture: String,
    val stops: List<String>
)

data class MealMenu(
    val mealName: String,
    val timing: String,
    val canteenSpecials: List<String>,
    val hostelMessItems: List<String>
)

data class AcademicEvent(
    val dateLabel: String,
    val title: String,
    val category: String,
    val note: String
)

data class CampusClub(
    val id: String,
    val name: String,
    val category: String,
    val leadName: String,
    val deadline: String,
    val meetingSpot: String,
    val tagline: String,
    val socialHandle: String
)

data class EmergencyContact(
    val id: String,
    val title: String,
    val subtitle: String,
    val phoneNumber: String,
    val availability: String,
    val isPrimarySos: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
