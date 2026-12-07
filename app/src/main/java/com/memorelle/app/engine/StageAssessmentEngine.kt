package com.memorelle.app.engine

import com.memorelle.app.domain.model.EstimatedStage
import com.memorelle.app.domain.model.StageAssessmentResult
import com.memorelle.app.domain.model.StageQuestion
import java.time.LocalDate

class StageAssessmentEngine {

    val questions: List<StageQuestion> = listOf(
        StageQuestion(
            id = 1,
            promptEn = "Recent memory (names, recent events, appointments):",
            promptRu = "Qareebi yaadasht (naam, haaliya waqiat, appointments):",
            promptUr = "حالیہ یادداشت (نام، حالیہ واقعات، ملاقاتیں):",
            options = listOf(
                "Occasionally forgets recent details but manages with notes (1)" to 1,
                "Frequently forgets recent conversations and repeats questions (2)" to 2,
                "Forgets very recent events within minutes; needs constant cues (3)" to 3
            )
        ),
        StageQuestion(
            id = 2,
            promptEn = "Daily routine & self-care (dressing, meals, medicines):",
            promptRu = "Rozmarra ke kaam (kapray, khana, dawai):",
            promptUr = "روزمرہ کے کام (لباس، کھانا، دوائی):",
            options = listOf(
                "Independent; needs minor reminders for medicines (1)" to 1,
                "Needs step-by-step verbal or voice reminders for daily tasks (2)" to 2,
                "Requires hands-on assistance for dressing, meals, and hygiene (3)" to 3
            )
        ),
        StageQuestion(
            id = 3,
            promptEn = "Orientation & wandering risk (time, familiar places):",
            promptRu = "Waqt aur jagah ki pehchan / bhatakne ka khatra:",
            promptUr = "وقت اور جگہ کی پہچان / بھٹکنے کا خطرہ:",
            options = listOf(
                "Knows familiar routes; rarely disoriented (1)" to 1,
                "Gets confused about time of day or unfamiliar places (2)" to 2,
                "May wander outside home if unsupervised; needs Safe Zone active (3)" to 3
            )
        ),
        StageQuestion(
            id = 4,
            promptEn = "Communication & recognition of family:",
            promptRu = "Baat-cheet aur ghar walon ki pehchan:",
            promptUr = "بات چیت اور گھر والوں کی پہچان:",
            options = listOf(
                "Occasional word-finding pauses; recognizes all family (1)" to 1,
                "Sometimes mixes up names or struggles with complex sentences (2)" to 2,
                "Limited speech; responds best to calm tone, photos, and familiar voices (3)" to 3
            )
        )
    )

    fun evaluate(answers: Map<Int, Int>): StageAssessmentResult {
        val total = answers.values.sum().coerceAtLeast(questions.size)
        val avg = total.toDouble() / questions.size.coerceAtLeast(1)

        val stage = when {
            avg < 1.6 -> EstimatedStage.MILD
            avg < 2.4 -> EstimatedStage.MODERATE
            else -> EstimatedStage.MODERATE_SEVERE
        }

        val rationale = "Caregiver-rated score $total/${questions.size * 3} (avg ${"%.1f".format(avg)}). " +
            "This is an estimated stage for routine & activity support only, not a medical diagnosis. " +
            "Please confirm before updating the care plan."

        return StageAssessmentResult(
            totalScore = total,
            suggestedStage = stage,
            rationale = rationale,
            assessedAt = LocalDate.now().toString()
        )
    }
}
