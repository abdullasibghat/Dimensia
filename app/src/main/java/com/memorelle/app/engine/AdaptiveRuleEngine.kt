package com.memorelle.app.engine

import com.memorelle.app.domain.model.BehaviourLog
import com.memorelle.app.domain.model.BehaviourType
import com.memorelle.app.domain.model.GameSession
import com.memorelle.app.domain.model.PlanSuggestion
import com.memorelle.app.domain.model.SuggestionStatus
import com.memorelle.app.domain.model.SustainedDeclineAlert
import com.memorelle.app.domain.model.TriggerInsight
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Explainable rule engine for Memorelle.
 * Adjusts game difficulty in small steps based on accuracy, response time, and logged distress,
 * surfaces possible triggers from behaviour logs, and flags sustained decline for a doctor visit.
 * Every plan change requires explicit caregiver approval.
 */
class AdaptiveRuleEngine {

    fun generateSuggestions(
        sessions: List<GameSession>,
        logs: List<BehaviourLog>
    ): List<PlanSuggestion> {
        if (sessions.isEmpty()) return emptyList()
        val nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        val suggestions = mutableListOf<PlanSuggestion>()

        val recentDistress = logs.take(5).count {
            it.behaviourType == BehaviourType.AGITATION || it.behaviourType == BehaviourType.CONFUSION
        }

        val byGame = sessions.groupBy { it.gameType }
        for ((gameType, gameSessions) in byGame) {
            val recent = gameSessions.take(3)
            if (recent.isEmpty()) continue
            val avgAcc = recent.map { it.accuracyPct }.average()
            val avgTime = recent.map { it.avgResponseTimeSec }.average()
            val anyDistress = recent.any { it.distressFlagged }
            val currentDiff = recent.first().difficultyLevel

            when {
                (anyDistress || avgAcc < 55.0 || recentDistress >= 3) && currentDiff > 1 -> {
                    suggestions.add(
                        PlanSuggestion(
                            id = gameType.ordinal.toLong() + 100,
                            createdAt = nowStr,
                            title = "Ease ${gameType.label} to Level ${currentDiff - 1}",
                            explanation = "Recent accuracy is ${"%.0f".format(avgAcc)}% with distress/fatigue signals. Stepping down difficulty reduces frustration.",
                            targetGame = gameType,
                            suggestedDifficulty = currentDiff - 1,
                            status = SuggestionStatus.PENDING
                        )
                    )
                }
                avgAcc >= 85.0 && avgTime <= 8.0 && !anyDistress && currentDiff < 3 && recent.size >= 2 -> {
                    suggestions.add(
                        PlanSuggestion(
                            id = gameType.ordinal.toLong() + 200,
                            createdAt = nowStr,
                            title = "Step up ${gameType.label} to Level ${currentDiff + 1}",
                            explanation = "High accuracy (${"%.0f".format(avgAcc)}%) and calm response (${"%.1f".format(avgTime)}s). Ready for a gentle step up.",
                            targetGame = gameType,
                            suggestedDifficulty = currentDiff + 1,
                            status = SuggestionStatus.PENDING
                        )
                    )
                }
            }
        }
        return suggestions
    }

    fun extractPossibleTriggers(logs: List<BehaviourLog>): List<TriggerInsight> {
        if (logs.isEmpty()) return emptyList()
        val counts = mutableMapOf<String, Int>()
        for (log in logs) {
            if (log.behaviourType == BehaviourType.POSITIVE_ENGAGEMENT) continue
            for (tag in log.triggerTags) {
                val clean = tag.trim()
                if (clean.isNotBlank()) {
                    counts[clean] = (counts[clean] ?: 0) + 1
                }
            }
        }
        return counts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (tag, count) ->
                TriggerInsight(
                    triggerTag = tag,
                    count = count,
                    summary = "Possible trigger: '$tag' appeared in $count behaviour log(s)."
                )
            }
    }

    fun checkSustainedDecline(
        sessions: List<GameSession>,
        logs: List<BehaviourLog>
    ): SustainedDeclineAlert {
        if (sessions.size < 4) {
            return SustainedDeclineAlert(false, "Need at least 4 activity sessions to assess trend.")
        }
        val recent3 = sessions.take(3).map { it.accuracyPct }.average()
        val older = sessions.drop(3).take(5).map { it.accuracyPct }.average()
        val highSeverityCount = logs.take(7).count { it.severity >= 3 }

        return if ((older - recent3 >= 20.0) || highSeverityCount >= 3) {
            SustainedDeclineAlert(
                isFlagged = true,
                message = "Sustained change noticed: recent activity accuracy dropped (${"%.0f".format(older)}% → ${"%.0f".format(recent3)}%) or high-severity logs increased. Consider sharing the Doctor PDF Report at your next clinic visit."
            )
        } else {
            SustainedDeclineAlert(
                isFlagged = false,
                message = "Engagement and routine patterns are stable."
            )
        }
    }
}
