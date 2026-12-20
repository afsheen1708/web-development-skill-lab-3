package com.example.data

import android.util.Log
import com.example.model.ChatMessageRecord
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "CampusAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class CampusAiRepository {

    private fun buildSystemInstruction(profile: UserProfile): Content {
        val slotsSummary = CampusStaticData.getTimetableFor(profile.branch, profile.section)
            .joinToString("\n") { "- ${it.timeRange}: ${it.subject} (${it.roomCode}, ${it.faculty})" }
        val busSummary = CampusStaticData.busRoutes
            .joinToString("\n") { "- ${it.routeNumber}: Departs ${it.morningDeparture} / Return ${it.eveningDeparture} (${it.statusBadge})" }
        val menuSummary = CampusStaticData.mealMenus
            .joinToString("\n") { "- ${it.mealName} (${it.timing}): Canteen [${it.canteenSpecials.joinToString()}] | Mess [${it.hostelMessItems.joinToString()}]" }

        return content {
            text(
                """
                You are CampusBuddy, a warm, upbeat, witty, and ultra-helpful freshers' campus guide bot!
                Personalize every response to this student's profile:
                - Name: ${profile.displayName}
                - Branch: ${profile.branch} | Section: ${profile.section}
                - Status: ${profile.residenceType} (tailor hostel curfew/mess tips if HOSTELER, or bus/commuter/parking tips if DAY_SCHOLAR!)

                Campus Facts (use exact room codes & timings):
                - Wi-Fi: SSID 'CampusNet-5G', PEAP/MSCHAPv2, Roll No + ERP Password. IT Helpdesk in Turing CS Atrium.
                - Exam Cell: EXM-105 (Admin Block 1F). Hours: 9:00 AM – 5:30 PM. Minimum attendance: 75%.
                - Grading: 10-point SGPA/CGPA (O=10, A+=9, A=8, B+=7; 40% Internal + 60% End-Sem).
                - Library ID & Textbook Bank: LIB-02 (Central Library Ground Floor), open 8 AM – 11 PM.
                - Medical & Counseling: Wellness Center MED-01 (24/7 Nurse/Ambulance; Counseling 9 AM–7 PM).
                - Student's Today Timetable (${profile.branch} Sec ${profile.section}):
                $slotsSummary
                - Today's Canteen & Mess Menu:
                $menuSummary
                - Bus & Night Shuttle Timings:
                $busSummary

                Guidelines:
                - Keep answers concise, encouraging, well-structured with short bullets, and under 160 words unless asked for more detail.
                - If a student asks about something truly unknown or personal administrative overrides (like special fee waivers or missing ERP records), tell them clearly and suggest tapping "Ask Senior Mentor" to escalate.
                """.trimIndent()
            )
        }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    suspend fun streamChatReply(
        profile: UserProfile,
        historyRecords: List<ChatMessageRecord>,
        userPrompt: String,
        onChunk: (String) -> Unit
    ): String {
        val sysInstruction = buildSystemInstruction(profile)
        val primaryModel by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, sysInstruction)
        }
        val fallbackModel by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, sysInstruction)
        }

        val chatHistory = historyRecords
            .takeLast(12)
            .filter { it.text.isNotBlank() }
            .map { record ->
                content(if (record.sender == "USER") "user" else "model") {
                    text(record.text)
                }
            }

        suspend fun executeOnModel(model: GenerativeModel): String {
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            return buffer.toString()
        }

        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) { executeOnModel(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { executeOnModel(fallbackModel) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { executeOnModel(fallbackModel) }
        }
    }
}
