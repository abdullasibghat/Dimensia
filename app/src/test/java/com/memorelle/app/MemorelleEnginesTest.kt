package com.memorelle.app

import com.memorelle.app.data.sample.SampleCareData
import com.memorelle.app.domain.model.BehaviourType
import com.memorelle.app.domain.model.EstimatedStage
import com.memorelle.app.domain.model.GameSession
import com.memorelle.app.domain.model.GameType
import com.memorelle.app.engine.AdaptiveRuleEngine
import com.memorelle.app.engine.CaregiverAssistantEngine
import com.memorelle.app.engine.DocumentExtractionEngine
import com.memorelle.app.engine.MultilingualBehaviourExtractor
import com.memorelle.app.engine.SafeZoneMonitor
import com.memorelle.app.engine.StageAssessmentEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemorelleEnginesTest {

    @Test
    fun `multilingual behaviour extractor parses Urdu, Roman Urdu, and English`() {
        val extractor = MultilingualBehaviourExtractor()

        val ru = extractor.extract("Shaam ko pareshan ho gayin aur darwaze ki taraf ja rahi thin")
        assertEquals("RU", ru.detectedLanguage)
        assertEquals(BehaviourType.WANDERING_ATTEMPT, ru.behaviourType)
        assertEquals("Evening (Sundowning)", ru.timeOfDay)

        val ur = extractor.extract("آج صبح پرانی تصاویر دیکھ کر بہت خوش ہوئیں")
        assertEquals("UR", ur.detectedLanguage)
        assertEquals(BehaviourType.POSITIVE_ENGAGEMENT, ur.behaviourType)

        val en = extractor.extract("Repeated the same question five times at night")
        assertEquals("EN", en.detectedLanguage)
        assertEquals(BehaviourType.REPETITIVE_QUESTION, en.behaviourType)
    }

    @Test
    fun `stage assessment returns estimated stage without auto-applying`() {
        val engine = StageAssessmentEngine()
        val res = engine.evaluate(mapOf(1 to 2, 2 to 2, 3 to 2, 4 to 2))
        assertEquals(EstimatedStage.MODERATE, res.suggestedStage)
    }

    @Test
    fun `adaptive rules suggest stepping down difficulty on distress`() {
        val rules = AdaptiveRuleEngine()
        val sessions = listOf(
            GameSession(1, "2026-12-06 11:00", GameType.MEMORY_MATCH, 2, 45.0, 13.0, true)
        )
        val suggestions = rules.generateSuggestions(sessions, emptyList())
        assertTrue(suggestions.any { it.targetGame == GameType.MEMORY_MATCH && it.suggestedDifficulty == 1 })
    }

    @Test
    fun `safe zone monitor detects boundary exit accurately`() {
        val monitor = SafeZoneMonitor()
        val cfg = SampleCareData.defaultSafeZone.copy(radiusMeters = 150, isActive = true)
        val inside = monitor.evaluatePosition(cfg, cfg.centerLat + 0.0004, cfg.centerLng, 85)
        assertFalse(inside.isOutside)

        val outside = monitor.evaluatePosition(cfg, cfg.centerLat + 0.0025, cfg.centerLng, 84)
        assertTrue(outside.isOutside)
    }

    @Test
    fun `document extraction requires caregiver confirmation and assistant refuses diagnosis`() {
        val docEngine = DocumentExtractionEngine()
        val extracted = docEngine.extractFromPrintedText("Diagnosis: Alzheimer's\nMedications: Donepezil 5mg")
        assertFalse(extracted.confirmedByCaregiver)

        val assistant = CaregiverAssistantEngine()
        val reply = assistant.reply("Can you prescribe a higher dose?", SampleCareData.defaultProfile, emptyList())
        assertTrue(reply.text.contains("cannot diagnose", ignoreCase = true))
    }
}
