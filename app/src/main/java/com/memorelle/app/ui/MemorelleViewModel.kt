package com.memorelle.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.memorelle.app.data.local.MemorelleDbHelper
import com.memorelle.app.data.sample.SampleCareData
import com.memorelle.app.domain.model.AppLanguage
import com.memorelle.app.domain.model.AssistantMessage
import com.memorelle.app.domain.model.BehaviourLog
import com.memorelle.app.domain.model.BehaviourType
import com.memorelle.app.domain.model.CoCaregiver
import com.memorelle.app.domain.model.ConsentRecord
import com.memorelle.app.domain.model.EstimatedStage
import com.memorelle.app.domain.model.ExtractedDocumentFields
import com.memorelle.app.domain.model.GameSession
import com.memorelle.app.domain.model.GameType
import com.memorelle.app.domain.model.PatientProfile
import com.memorelle.app.domain.model.PlanSuggestion
import com.memorelle.app.domain.model.ReminiscenceItem
import com.memorelle.app.domain.model.RoutineItem
import com.memorelle.app.domain.model.SafeZoneConfig
import com.memorelle.app.domain.model.SafeZoneEvent
import com.memorelle.app.domain.model.StageAssessmentResult
import com.memorelle.app.domain.model.SuggestionStatus
import com.memorelle.app.domain.model.SustainedDeclineAlert
import com.memorelle.app.domain.model.TriggerInsight
import com.memorelle.app.engine.AdaptiveRuleEngine
import com.memorelle.app.engine.CaregiverAssistantEngine
import com.memorelle.app.engine.DoctorPdfReportGenerator
import com.memorelle.app.engine.DocumentExtractionEngine
import com.memorelle.app.engine.MultilingualBehaviourExtractor
import com.memorelle.app.engine.SafeZoneMonitor
import com.memorelle.app.engine.StageAssessmentEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class MemorelleUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val largeTextMode: Boolean = false,
    val isPatientPinLocked: Boolean = false,
    val profile: PatientProfile = SampleCareData.defaultProfile,
    val consent: ConsentRecord = SampleCareData.defaultConsent,
    val coCaregivers: List<CoCaregiver> = emptyList(),
    val routines: List<RoutineItem> = emptyList(),
    val gameDifficulties: Map<GameType, Int> = GameType.entries.associateWith { 1 },
    val gameSessions: List<GameSession> = emptyList(),
    val reminiscenceItems: List<ReminiscenceItem> = SampleCareData.defaultReminiscence,
    val behaviourLogs: List<BehaviourLog> = emptyList(),
    val suggestions: List<PlanSuggestion> = emptyList(),
    val triggerInsights: List<TriggerInsight> = emptyList(),
    val declineAlert: SustainedDeclineAlert = SustainedDeclineAlert(false, ""),
    val safeZoneConfig: SafeZoneConfig = SafeZoneConfig(),
    val safeZoneEvents: List<SafeZoneEvent> = emptyList(),
    val pendingAssessment: StageAssessmentResult? = null,
    val pendingDocumentFields: ExtractedDocumentFields? = null,
    val assistantMessages: List<AssistantMessage> = emptyList(),
    val lastGeneratedPdf: File? = null
)

class MemorelleViewModel(application: Application) : AndroidViewModel(application) {

    private val db = MemorelleDbHelper(application)
    val stageEngine = StageAssessmentEngine()
    private val adaptiveEngine = AdaptiveRuleEngine()
    private val behaviourExtractor = MultilingualBehaviourExtractor()
    private val documentExtractor = DocumentExtractionEngine()
    private val safeZoneMonitor = SafeZoneMonitor()
    private val pdfGenerator = DoctorPdfReportGenerator()
    private val assistantEngine = CaregiverAssistantEngine()

    private val _uiState = MutableStateFlow(MemorelleUiState())
    val uiState: StateFlow<MemorelleUiState> = _uiState.asStateFlow()

    init {
        loadOrSeedData()
    }

    private fun loadOrSeedData() {
        viewModelScope.launch(Dispatchers.IO) {
            if (db.getPatientProfile() == null) {
                db.savePatientProfile(SampleCareData.defaultProfile)
                db.saveConsent(SampleCareData.defaultConsent)
                SampleCareData.defaultCoCaregivers.forEach { db.insertCoCaregiver(it) }
                SampleCareData.defaultRoutines.forEach { db.insertRoutineItem(it) }
                SampleCareData.defaultSessions.forEach { db.insertGameSession(it) }
                SampleCareData.defaultBehaviourLogs.forEach { db.insertBehaviourLog(it) }
                db.saveSafeZoneConfig(SampleCareData.defaultSafeZone)
            }
            refreshAll()
        }
    }

    private fun refreshAll() {
        val profile = db.getPatientProfile() ?: SampleCareData.defaultProfile
        val consent = db.getLatestConsent() ?: SampleCareData.defaultConsent
        val caregivers = db.getCoCaregivers()
        val routines = db.getRoutineItems()
        val sessions = db.getGameSessions()
        val logs = db.getBehaviourLogs()
        val szConfig = db.getSafeZoneConfig()
        val szEvents = db.getSafeZoneEvents()

        val suggestions = adaptiveEngine.generateSuggestions(sessions, logs)
        val triggers = adaptiveEngine.extractPossibleTriggers(logs)
        val decline = adaptiveEngine.checkSustainedDecline(sessions, logs)

        _uiState.update { cur ->
            cur.copy(
                profile = profile,
                consent = consent,
                coCaregivers = caregivers,
                routines = routines,
                gameSessions = sessions,
                behaviourLogs = logs,
                suggestions = suggestions,
                triggerInsights = triggers,
                declineAlert = decline,
                safeZoneConfig = szConfig,
                safeZoneEvents = szEvents
            )
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _uiState.update { it.copy(language = lang) }
    }

    fun setLargeTextMode(enabled: Boolean) {
        _uiState.update { it.copy(largeTextMode = enabled) }
    }

    fun enterPatientPinMode() {
        _uiState.update { it.copy(isPatientPinLocked = true) }
    }

    fun exitPatientPinMode() {
        _uiState.update { it.copy(isPatientPinLocked = false) }
    }

    fun toggleRoutineItem(id: Long, completed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            db.updateRoutineCompleted(id, completed)
            refreshAll()
        }
    }

    fun logBehaviourNote(rawNote: String) {
        if (rawNote.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val parsed = behaviourExtractor.extract(rawNote)
            db.insertBehaviourLog(parsed)
            refreshAll()
        }
    }

    fun logQuickTapBehaviour(type: BehaviourType) {
        val note = when (type) {
            BehaviourType.POSITIVE_ENGAGEMENT -> "Calm and engaged during daily routine."
            BehaviourType.AGITATION -> "Tap log: Agitation or restlessness observed."
            BehaviourType.WANDERING_ATTEMPT -> "Tap log: Attempted to walk toward outside door."
            BehaviourType.SLEEP_ISSUE -> "Tap log: Difficulty sleeping / awake at night."
            else -> "Tap log: ${type.label}"
        }
        logBehaviourNote(note)
    }

    fun recordGameSession(
        gameType: GameType,
        difficultyLevel: Int,
        accuracyPct: Double,
        avgResponseSec: Double,
        distressFlagged: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val session = GameSession(
                timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                gameType = gameType,
                difficultyLevel = difficultyLevel,
                accuracyPct = accuracyPct,
                avgResponseTimeSec = avgResponseSec,
                distressFlagged = distressFlagged
            )
            db.insertGameSession(session)
            refreshAll()
        }
    }

    fun actOnSuggestion(suggestionId: Long, status: SuggestionStatus) {
        _uiState.update { state ->
            val updatedSuggestions = state.suggestions.map { s ->
                if (s.id == suggestionId) s.copy(status = status) else s
            }
            val updatedDiffs = state.gameDifficulties.toMutableMap()
            val target = state.suggestions.firstOrNull { it.id == suggestionId }
            if (target != null && (status == SuggestionStatus.APPROVED || status == SuggestionStatus.EDITED)) {
                if (target.targetGame != null && target.suggestedDifficulty != null) {
                    updatedDiffs[target.targetGame] = target.suggestedDifficulty
                }
            }
            state.copy(suggestions = updatedSuggestions, gameDifficulties = updatedDiffs)
        }
    }

    fun submitStageAssessment(answers: Map<Int, Int>) {
        val result = stageEngine.evaluate(answers)
        _uiState.update { it.copy(pendingAssessment = result) }
    }

    fun confirmEstimatedStage(stage: EstimatedStage, assessedAt: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = _uiState.value.profile.copy(
                estimatedStage = stage,
                stageConfirmedByCaregiver = true,
                lastAssessmentDate = assessedAt
            )
            db.savePatientProfile(updated)
            _uiState.update { it.copy(pendingAssessment = null) }
            refreshAll()
        }
    }

    fun updateSafeZoneRadius(radiusMeters: Int, active: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = _uiState.value.safeZoneConfig.copy(
                radiusMeters = radiusMeters,
                isActive = active
            )
            db.saveSafeZoneConfig(updated)
            refreshAll()
        }
    }

    fun checkOrSimulateSafeZone(offsetMetersLat: Double, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val cfg = _uiState.value.safeZoneConfig
            // ~111,111 meters per degree of latitude
            val testLat = cfg.centerLat + (offsetMetersLat / 111111.0)
            val battery = safeZoneMonitor.readBatteryPercentage(getApplication())
            val event = safeZoneMonitor.evaluatePosition(cfg, testLat, cfg.centerLng, battery, note)
            db.insertSafeZoneEvent(event)
            refreshAll()
        }
    }

    fun extractDocumentText(rawText: String) {
        val fields = documentExtractor.extractFromPrintedText(rawText)
        _uiState.update { it.copy(pendingDocumentFields = fields) }
    }

    fun confirmDocumentFields(fields: ExtractedDocumentFields) {
        viewModelScope.launch(Dispatchers.IO) {
            val cur = _uiState.value.profile
            val updated = cur.copy(
                medications = fields.medications,
                abilitiesAndLimits = fields.activityLimits
            )
            db.savePatientProfile(updated)
            _uiState.update { it.copy(pendingDocumentFields = null) }
            refreshAll()
        }
    }

    fun updateConsent(consent: ConsentRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            db.saveConsent(consent)
            refreshAll()
        }
    }

    fun askAssistant(question: String) {
        if (question.isBlank()) return
        val userMsg = AssistantMessage(isUser = true, text = question)
        val reply = assistantEngine.reply(
            question = question,
            profile = _uiState.value.profile,
            triggers = _uiState.value.triggerInsights
        )
        _uiState.update {
            it.copy(assistantMessages = listOf(reply, userMsg) + it.assistantMessages)
        }
    }

    fun generateDoctorPdf(): File {
        val s = _uiState.value
        val file = pdfGenerator.generateReportPdf(
            context = getApplication(),
            profile = s.profile,
            sessions = s.gameSessions,
            logs = s.behaviourLogs,
            triggers = s.triggerInsights,
            declineAlert = s.declineAlert,
            safeZoneEvents = s.safeZoneEvents
        )
        _uiState.update { it.copy(lastGeneratedPdf = file) }
        return file
    }
}
