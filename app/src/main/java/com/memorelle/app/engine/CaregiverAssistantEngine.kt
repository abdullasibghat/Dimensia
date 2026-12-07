package com.memorelle.app.engine

import com.memorelle.app.domain.model.AssistantMessage
import com.memorelle.app.domain.model.PatientProfile
import com.memorelle.app.domain.model.TriggerInsight
import java.util.Locale

/**
 * Narrow, text-only Caregiver Assistant grounded in vetted dementia-care guidance
 * and the confirmed patient profile. Never diagnoses or prescribes medication.
 */
class CaregiverAssistantEngine {

    fun reply(
        question: String,
        profile: PatientProfile,
        triggers: List<TriggerInsight>
    ): AssistantMessage {
        val q = question.lowercase(Locale.ENGLISH).trim()

        if (q.contains("diagnos") || q.contains("prescrib") || q.contains("dose") || q.contains("dosage") || q.contains("cure")) {
            return AssistantMessage(
                isUser = false,
                text = "Memorelle cannot diagnose dementia, prescribe medicines, or change dosages. Please consult ${profile.name}'s doctor or neurologist. You can export the Doctor PDF Report from the Insights tab to share recent logs.",
                groundingNote = "Safety guardrail: Medical diagnosis/prescribing refused."
            )
        }

        val response = when {
            q.contains("sundown") || q.contains("evening") || q.contains("shaam") || q.contains("agitat") || q.contains("pareshan") -> {
                "For evening restlessness (sundowning) in ${profile.estimatedStage.label} stage:\n" +
                    "• Keep indoor lighting warm and bright before dusk to reduce shadows.\n" +
                    "• Switch to calm reminiscence (e.g., family photos or soothing ghazals) instead of challenging memory games.\n" +
                    "• Offer a light snack or tea and keep a familiar caregiver voice nearby."
            }
            q.contains("wander") || q.contains("door") || q.contains("bahar") || q.contains("safe") -> {
                "Wandering prevention tips for ${profile.name}:\n" +
                    "• Ensure the Safe Zone is active (currently set for ${profile.estimatedStage.label} support) and the patient's phone is charged with GPS enabled.\n" +
                    "• Keep external doors calmly out of direct line of sight in the evening.\n" +
                    "• Emergency contact on file: ${profile.emergencyContactName} (${profile.emergencyContactPhone})."
            }
            q.contains("trigger") || q.contains("why") || q.contains("pattern") -> {
                if (triggers.isEmpty()) {
                    "No repeated triggers have been logged yet. Keep logging behaviour notes in Urdu, Roman Urdu, or English to surface possible patterns."
                } else {
                    "Possible triggers observed in recent logs (frequency only, not medical proof):\n" +
                        triggers.joinToString("\n") { "• ${it.summary}" }
                }
            }
            q.contains("game") || q.contains("difficulty") || q.contains("adapt") -> {
                "Memorelle adjusts game difficulty in small steps based on accuracy, response time, and logged distress. " +
                    "When frustration or low accuracy occurs, it suggests stepping down to keep the activity enjoyable. Every change waits for your approval."
            }
            else -> {
                "Supporting ${profile.name} (${profile.estimatedStage.label} stage):\n" +
                    "• Abilities & limits: ${profile.abilitiesAndLimits}\n" +
                    "• Ask me about sundowning/evening agitation, wandering safety, possible triggers, or why a game difficulty change was suggested."
            }
        }

        return AssistantMessage(
            isUser = false,
            text = response,
            groundingNote = "Grounded in confirmed profile (${profile.estimatedStage.label}) & vetted caregiver guidance."
        )
    }
}
