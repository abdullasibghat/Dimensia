package com.memorelle.app.data.sample

import com.memorelle.app.domain.model.BehaviourLog
import com.memorelle.app.domain.model.BehaviourType
import com.memorelle.app.domain.model.CaregiverRole
import com.memorelle.app.domain.model.CoCaregiver
import com.memorelle.app.domain.model.ConsentRecord
import com.memorelle.app.domain.model.EstimatedStage
import com.memorelle.app.domain.model.GameSession
import com.memorelle.app.domain.model.GameType
import com.memorelle.app.domain.model.PatientProfile
import com.memorelle.app.domain.model.ReminiscenceItem
import com.memorelle.app.domain.model.ReminiscenceType
import com.memorelle.app.domain.model.RoutineCategory
import com.memorelle.app.domain.model.RoutineItem
import com.memorelle.app.domain.model.SafeZoneConfig

object SampleCareData {

    val defaultProfile = PatientProfile(
        id = 1,
        name = "Zahida Begum (Dadi)",
        age = 74,
        estimatedStage = EstimatedStage.MODERATE,
        stageConfirmedByCaregiver = true,
        abilitiesAndLimits = "Enjoys family photos, tea time, and short walks in the courtyard. Avoids loud crowds.",
        medications = "Donepezil 5mg (Evening), Vitamin B12 (Morning)",
        emergencyContactName = "Rija (Daughter)",
        emergencyContactPhone = "+92 300 1234567",
        patientModePin = "1234",
        lastAssessmentDate = "2026-12-01"
    )

    val defaultConsent = ConsentRecord(
        version = "v1.0",
        timestamp = "2026-12-01 09:00",
        photosConsent = true,
        voiceConsent = true,
        locationConsent = true,
        aiProcessingConsent = true
    )

    val defaultCoCaregivers = listOf(
        CoCaregiver(1, "Rija", "Daughter", CaregiverRole.PRIMARY_CAREGIVER),
        CoCaregiver(2, "Hassan", "Niece", CaregiverRole.CO_CAREGIVER),
        CoCaregiver(3, "Umar", "Grandson", CaregiverRole.VIEWER)
    )

    val defaultRoutines = listOf(
        RoutineItem(
            timeSlot = "08:30 AM",
            titleEn = "Morning Tea & Vitamin B12",
            titleRu = "Subah ki chai aur Vitamin B12",
            titleUr = "صبح کی چائے اور وٹامن بی 12",
            category = RoutineCategory.MEDICATION,
            hasFamiliarVoiceNote = true,
            voiceNoteLabel = "Hassan's voice reminder"
        ),
        RoutineItem(
            timeSlot = "11:00 AM",
            titleEn = "Familiar Faces Memory Activity",
            titleRu = "Ghar walon ki tasveer pehchan game",
            titleUr = "خاندان کی تصاویر پہچاننے کی سرگرمی",
            category = RoutineCategory.ACTIVITY
        ),
        RoutineItem(
            timeSlot = "01:30 PM",
            titleEn = "Lunch & Water Hydration",
            titleRu = "Dopehar ka khana aur paani",
            titleUr = "دوپہر کا کھانا اور پانی",
            category = RoutineCategory.MEAL
        ),
        RoutineItem(
            timeSlot = "05:00 PM",
            titleEn = "Calm Courtyard Walk & Reminiscence",
            titleRu = "Shaam ki sair aur purani yaadein",
            titleUr = "شام کی چہل قدمی اور پرانی یادیں",
            category = RoutineCategory.ACTIVITY
        ),
        RoutineItem(
            timeSlot = "08:30 PM",
            titleEn = "Evening Medicine (Donepezil 5mg)",
            titleRu = "Raat ki dawai (Donepezil 5mg)",
            titleUr = "رات کی دوائی (ڈونیپیزل)",
            category = RoutineCategory.MEDICATION,
            hasFamiliarVoiceNote = true,
            voiceNoteLabel = "Rija's calm bedtime note"
        )
    )

    val defaultReminiscence = listOf(
        ReminiscenceItem(1, ReminiscenceType.PHOTO, "Eid Family Gathering 2019", "Smiling with grandchildren in Lahore garden.", "Rija & Kids"),
        ReminiscenceItem(2, ReminiscenceType.VOICE_NOTE, "Good Morning Ammi", "Gentle morning greeting from Rija.", "Rija (Daughter)"),
        ReminiscenceItem(3, ReminiscenceType.SONG, "Classic Ghazal (Mehdi Hassan)", "Soothing evening music for sundowning calm.", "Family Playlist")
    )

    val defaultSessions = listOf(
        GameSession(1, "2026-12-06 11:15", GameType.FAMILIAR_FACES, 2, 90.0, 5.4, false),
        GameSession(2, "2026-12-05 11:20", GameType.FAMILIAR_FACES, 2, 87.5, 6.1, false),
        GameSession(3, "2026-12-04 16:45", GameType.MEMORY_MATCH, 2, 48.0, 12.5, true),
        GameSession(4, "2026-12-03 11:00", GameType.WORD_RECALL, 1, 80.0, 7.2, false)
    )

    val defaultBehaviourLogs = listOf(
        BehaviourLog(
            id = 1,
            timestamp = "2026-12-05 18:10",
            rawNote = "Shaam ko maghrib ke waqt thori pareshan aur bechain ho gayin, darwaze ki taraf ja rahi thin.",
            detectedLanguage = "RU",
            behaviourType = BehaviourType.WANDERING_ATTEMPT,
            timeOfDay = "Evening (Sundowning)",
            possibleContext = "Dusk / low indoor lighting near main door",
            triggerTags = listOf("Evening/Sundowning", "Doorway"),
            severity = 3
        ),
        BehaviourLog(
            id = 2,
            timestamp = "2026-12-04 17:00",
            rawNote = "Got frustrated during memory game when tired after tea.",
            detectedLanguage = "EN",
            behaviourType = BehaviourType.AGITATION,
            timeOfDay = "Afternoon",
            possibleContext = "Fatigue during cognitive activity",
            triggerTags = listOf("Fatigue", "Afternoon"),
            severity = 2
        ),
        BehaviourLog(
            id = 3,
            timestamp = "2026-12-03 11:30",
            rawNote = "آج صبح پرانی تصاویر دیکھ کر بہت خوش ہوئیں اور سب کے نام لیے۔",
            detectedLanguage = "UR",
            behaviourType = BehaviourType.POSITIVE_ENGAGEMENT,
            timeOfDay = "Morning",
            possibleContext = "Looking at familiar family photos",
            triggerTags = listOf("Family Photos", "Morning"),
            severity = 1
        )
    )

    val defaultSafeZone = SafeZoneConfig()
}
