package com.memorelle.app.engine

import com.memorelle.app.domain.model.ExtractedDocumentFields

/**
 * Extracts structured fields from printed / mixed Urdu-English prescriptions or doctor notes.
 * Per proposal Section 4 & 6: the caregiver MUST confirm every field before saving.
 */
class DocumentExtractionEngine {

    fun extractFromPrintedText(rawText: String): ExtractedDocumentFields {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }

        val diagnosis = lines.firstOrNull {
            it.contains("alzheimer", true) || it.contains("dementia", true) || it.contains("diagnosis", true)
        }?.substringAfter(":")?.trim().orEmpty().ifBlank { "Alzheimer's / Cognitive Support (Verify)" }

        val stage = lines.firstOrNull {
            it.contains("stage", true) || it.contains("mild", true) || it.contains("moderate", true)
        }?.substringAfter(":")?.trim().orEmpty().ifBlank { "Moderate (Verify with Doctor Note)" }

        val meds = lines.filter {
            it.contains("mg", true) || it.contains("tab", true) || it.contains("donepezil", true) ||
                it.contains("memantine", true) || it.contains("med", true) || it.contains("vitamin", true)
        }.joinToString("; ").ifBlank { "None detected — please enter manually" }

        val limits = lines.firstOrNull {
            it.contains("avoid", true) || it.contains("limit", true) || it.contains("precaution", true) ||
                it.contains("supervis", true)
        }?.substringAfter(":")?.trim().orEmpty().ifBlank { "Avoid overstimulation; supervise outdoor walks" }

        return ExtractedDocumentFields(
            diagnosisType = diagnosis,
            doctorStatedStage = stage,
            medications = meds,
            activityLimits = limits,
            confirmedByCaregiver = false
        )
    }
}
