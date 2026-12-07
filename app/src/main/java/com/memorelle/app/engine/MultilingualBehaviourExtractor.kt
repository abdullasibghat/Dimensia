package com.memorelle.app.engine

import com.memorelle.app.domain.model.BehaviourLog
import com.memorelle.app.domain.model.BehaviourType
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class MultilingualBehaviourExtractor {

    fun extract(rawNote: String): BehaviourLog {
        val text = rawNote.trim()
        val lower = text.lowercase(Locale.ENGLISH)
        val lang = detectLanguage(text)

        val behaviourType = when {
            containsAny(lower, listOf("wander", "door", "gate", "bahar", "bhatak", "darwaza", "نکل", "دروازے", "بھٹک")) ->
                BehaviourType.WANDERING_ATTEMPT
            containsAny(lower, listOf("sleep", "neend", "raat", "awake", "jag", "نیند", "رات", "جاگ")) ->
                BehaviourType.SLEEP_ISSUE
            containsAny(lower, listOf("repeat", "bar bar", "dobara", "same question", "بار بار", "پوچھ")) ->
                BehaviourType.REPETITIVE_QUESTION
            containsAny(lower, listOf("agitat", "angry", "frustrat", "gussa", "bechain", "pareshan", "غصہ", "بے چین", "پریشان")) ->
                BehaviourType.AGITATION
            containsAny(lower, listOf("confus", "forget", "bhool", "pehc", "uljhan", "بھول", "پہچان", "الجھن")) ->
                BehaviourType.CONFUSION
            containsAny(lower, listOf("sad", "cry", "udaas", "rona", "low mood", "اداس", "رونا")) ->
                BehaviourType.MOOD_DROP
            containsAny(lower, listOf("happy", "calm", "smile", "khush", "pur sukoon", "خوش", "پرسکون", "ہنسی")) ->
                BehaviourType.POSITIVE_ENGAGEMENT
            else -> BehaviourType.CONFUSION
        }

        val timeOfDay = when {
            containsAny(lower, listOf("morning", "subah", "fajr", "صبح")) -> "Morning"
            containsAny(lower, listOf("afternoon", "dopehar", "zuhr", "دوپہر")) -> "Afternoon"
            containsAny(lower, listOf("evening", "shaam", "maghrib", "dusk", "شام", "مغرب")) -> "Evening (Sundowning)"
            containsAny(lower, listOf("night", "raat", "isha", "رات")) -> "Night"
            else -> "Unspecified"
        }

        val triggers = mutableListOf<String>()
        if (timeOfDay.contains("Evening")) triggers.add("Evening/Sundowning")
        if (containsAny(lower, listOf("tired", "fatigue", "thak", "تھکن"))) triggers.add("Fatigue")
        if (containsAny(lower, listOf("noise", "loud", "crowd", "shor", "مہمان", "شور"))) triggers.add("Noise / Crowd")
        if (containsAny(lower, listOf("door", "gate", "darwaza", "دروازے"))) triggers.add("Doorway")
        if (containsAny(lower, listOf("game", "activity", "کھیل"))) triggers.add("Cognitive Activity")
        if (containsAny(lower, listOf("photo", "tasveer", "song", "music", "تصویر"))) triggers.add("Family Photos / Music")
        if (containsAny(lower, listOf("med", "dawai", "دوائی"))) triggers.add("Medication Time")

        val severity = when (behaviourType) {
            BehaviourType.WANDERING_ATTEMPT -> 3
            BehaviourType.AGITATION, BehaviourType.SLEEP_ISSUE -> if (triggers.size >= 2) 3 else 2
            BehaviourType.POSITIVE_ENGAGEMENT -> 1
            else -> 2
        }

        val context = if (triggers.isNotEmpty()) {
            "Possible context: ${triggers.joinToString(", ")}"
        } else {
            "Logged during $timeOfDay"
        }

        return BehaviourLog(
            timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
            rawNote = text,
            detectedLanguage = lang,
            behaviourType = behaviourType,
            timeOfDay = timeOfDay,
            possibleContext = context,
            triggerTags = triggers,
            severity = severity
        )
    }

    private fun detectLanguage(text: String): String {
        val hasArabicScript = text.any { it in '\u0600'..'\u06FF' }
        if (hasArabicScript) return "UR"
        val lower = text.lowercase(Locale.ENGLISH)
        val romanUrduMarkers = listOf(
            "shaam", "subah", "raat", "dopehar", "pareshan", "bechain", "darwaza",
            "gussa", "bhool", "neend", "khush", "udaas", "bar bar", "thak", "dawai", "tasveer", "hain", "tha", "thin"
        )
        return if (romanUrduMarkers.any { lower.contains(it) }) "RU" else "EN"
    }

    private fun containsAny(text: String, keywords: List<String>): Boolean =
        keywords.any { text.contains(it) }
}
