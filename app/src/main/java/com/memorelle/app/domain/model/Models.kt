package com.memorelle.app.domain.model

enum class AppLanguage(val label: String) {
    ENGLISH("English"),
    ROMAN_URDU("Roman Urdu"),
    URDU("اردو")
}

enum class EstimatedStage(val label: String, val description: String) {
    MILD("Mild (Early)", "Independent in basic tasks; mild short-term memory lapses and word-finding difficulty."),
    MODERATE("Moderate (Middle)", "Needs daily routine reminders, simplified choices, and supervision for safety."),
    MODERATE_SEVERE("Moderate-Severe", "Requires structured step-by-step support, familiar sensory cues, and close wandering protection.")
}

enum class CaregiverRole(val label: String) {
    PRIMARY_CAREGIVER("Primary Caregiver (Owner)"),
    CO_CAREGIVER("Co-Caregiver (Log & Activities)"),
    VIEWER("Family Viewer (Reports Only)")
}

data class ConsentRecord(
    val version: String = "v1.0",
    val timestamp: String,
    val photosConsent: Boolean,
    val voiceConsent: Boolean,
    val locationConsent: Boolean,
    val aiProcessingConsent: Boolean
)

data class PatientProfile(
    val id: Long = 1,
    val name: String,
    val age: Int,
    val estimatedStage: EstimatedStage,
    val stageConfirmedByCaregiver: Boolean,
    val abilitiesAndLimits: String,
    val medications: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String,
    val patientModePin: String = "1234",
    val lastAssessmentDate: String
)

data class CoCaregiver(
    val id: Long = 0,
    val name: String,
    val relation: String,
    val role: CaregiverRole
)

data class ExtractedDocumentFields(
    val diagnosisType: String,
    val doctorStatedStage: String,
    val medications: String,
    val activityLimits: String,
    val confirmedByCaregiver: Boolean = false
)

data class StageQuestion(
    val id: Int,
    val promptEn: String,
    val promptRu: String,
    val promptUr: String,
    val options: List<Pair<String, Int>> // label to score (1=Mild, 2=Moderate, 3=Moderate-Severe)
)

data class StageAssessmentResult(
    val totalScore: Int,
    val suggestedStage: EstimatedStage,
    val rationale: String,
    val assessedAt: String
)

enum class RoutineCategory(val label: String) {
    MEDICATION("Medication"),
    MEAL("Meal"),
    HYDRATION("Hydration"),
    ACTIVITY("Activity"),
    REST("Rest")
}

data class RoutineItem(
    val id: Long = 0,
    val timeSlot: String, // e.g. "08:30 AM"
    val titleEn: String,
    val titleRu: String,
    val titleUr: String,
    val category: RoutineCategory,
    val hasFamiliarVoiceNote: Boolean = false,
    val voiceNoteLabel: String = "",
    val completedToday: Boolean = false
)

enum class GameType(val label: String, val minStage: EstimatedStage) {
    MEMORY_MATCH("Photo Memory Match", EstimatedStage.MILD),
    FAMILIAR_FACES("Familiar Faces & Names", EstimatedStage.MILD),
    WORD_RECALL("Daily Word & Object Recall", EstimatedStage.MILD),
    SEQUENCE_ORDER("Morning Routine Sequence", EstimatedStage.MODERATE)
}

enum class GameDifficulty(val level: Int, val label: String) {
    EASY(1, "Easy (Gentle)"),
    MEDIUM(2, "Medium (Balanced)"),
    CHALLENGING(3, "Challenging")
}

data class GameSession(
    val id: Long = 0,
    val timestamp: String,
    val gameType: GameType,
    val difficultyLevel: Int,
    val accuracyPct: Double,
    val avgResponseTimeSec: Double,
    val distressFlagged: Boolean
)

enum class ReminiscenceType(val label: String) {
    PHOTO("Family Photo"),
    VOICE_NOTE("Familiar Voice Note"),
    SONG("Beloved Song")
}

data class ReminiscenceItem(
    val id: Long = 0,
    val type: ReminiscenceType,
    val title: String,
    val caption: String,
    val familyMemberName: String
)

enum class BehaviourType(val label: String) {
    AGITATION("Agitation / Restlessness"),
    CONFUSION("Confusion / Disorientation"),
    WANDERING_ATTEMPT("Wandering Attempt"),
    SLEEP_ISSUE("Sleep / Sundowning Issue"),
    MOOD_DROP("Low Mood / Sadness"),
    REPETITIVE_QUESTION("Repetitive Questioning"),
    POSITIVE_ENGAGEMENT("Positive Engagement / Calm")
}

data class BehaviourLog(
    val id: Long = 0,
    val timestamp: String,
    val rawNote: String,
    val detectedLanguage: String, // "EN", "RU", "UR"
    val behaviourType: BehaviourType,
    val timeOfDay: String,
    val possibleContext: String,
    val triggerTags: List<String>,
    val severity: Int // 1 (mild) to 3 (high)
)

enum class SuggestionStatus(val label: String) {
    PENDING("Pending Caregiver Approval"),
    APPROVED("Approved"),
    EDITED("Edited & Approved"),
    REJECTED("Rejected")
}

data class PlanSuggestion(
    val id: Long = 0,
    val createdAt: String,
    val title: String,
    val explanation: String,
    val targetGame: GameType?,
    val suggestedDifficulty: Int?,
    val status: SuggestionStatus = SuggestionStatus.PENDING
)

data class TriggerInsight(
    val triggerTag: String,
    val count: Int,
    val summary: String
)

data class SustainedDeclineAlert(
    val isFlagged: Boolean,
    val message: String
)

data class SafeZoneConfig(
    val centerLat: Double = 31.5204, // Lahore default
    val centerLng: Double = 74.3587,
    val radiusMeters: Int = 150,
    val locationName: String = "Home Safe Zone",
    val isActive: Boolean = true
)

data class SafeZoneEvent(
    val id: Long = 0,
    val timestamp: String,
    val distanceMeters: Double,
    val radiusMeters: Int,
    val isOutside: Boolean,
    val alertDelayMs: Long,
    val batteryLevelPct: Int,
    val note: String
)

data class AssistantMessage(
    val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val groundingNote: String? = null
)
