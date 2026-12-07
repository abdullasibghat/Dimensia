package com.memorelle.app.engine

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.memorelle.app.domain.model.BehaviourLog
import com.memorelle.app.domain.model.GameSession
import com.memorelle.app.domain.model.PatientProfile
import com.memorelle.app.domain.model.SafeZoneEvent
import com.memorelle.app.domain.model.SustainedDeclineAlert
import com.memorelle.app.domain.model.TriggerInsight
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

class DoctorPdfReportGenerator {

    fun generateReportPdf(
        context: Context,
        profile: PatientProfile,
        sessions: List<GameSession>,
        logs: List<BehaviourLog>,
        triggers: List<TriggerInsight>,
        declineAlert: SustainedDeclineAlert,
        safeZoneEvents: List<SafeZoneEvent>
    ): File {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(74, 63, 107)
            textSize = 20f
            isFakeBoldText = true
        }
        val headingPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 13f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10.5f
        }
        val disclaimerPaint = Paint().apply {
            color = Color.rgb(146, 64, 14)
            textSize = 9.5f
        }

        var y = 48f
        fun drawLine(text: String, paint: Paint = bodyPaint, step: Float = 16f) {
            if (y > 800f) return
            canvas.drawText(text.take(88), 40f, y, paint)
            y += step
        }

        drawLine("Memorelle — Caregiver Summary Report for Clinic Visit", titlePaint, 24f)
        drawLine("Generated: ${LocalDate.now()} | App supports routine & safety (not a medical diagnosis).", disclaimerPaint, 22f)

        drawLine("1. Patient Profile & Estimated Stage", headingPaint, 18f)
        drawLine("Name: ${profile.name} (Age ${profile.age})")
        drawLine("Caregiver-Confirmed Estimated Stage: ${profile.estimatedStage.label}")
        drawLine("Medications: ${profile.medications}")
        drawLine("Abilities & Limits: ${profile.abilitiesAndLimits}", step = 22f)

        drawLine("2. Cognitive Activity & Trend Summary (${sessions.size} sessions)", headingPaint, 18f)
        if (sessions.isNotEmpty()) {
            val avgAcc = sessions.map { it.accuracyPct }.average()
            val avgTime = sessions.map { it.avgResponseTimeSec }.average()
            drawLine("Average Accuracy: ${"%.1f".format(avgAcc)}% | Avg Response Time: ${"%.1f".format(avgTime)}s")
        }
        drawLine("Trend Flag: ${declineAlert.message}", step = 22f)

        drawLine("3. Recent Behaviour Logs & Possible Triggers (${logs.size} logs)", headingPaint, 18f)
        triggers.take(3).forEach { t ->
            drawLine("• ${t.summary}")
        }
        logs.take(5).forEach { l ->
            drawLine("• [${l.timestamp}] (${l.detectedLanguage}) ${l.behaviourType.label}: ${l.rawNote}")
        }
        y += 8f

        drawLine("4. Safe-Zone Wandering Events (${safeZoneEvents.count { it.isOutside }} outside alerts)", headingPaint, 18f)
        safeZoneEvents.take(4).forEach { ev ->
            drawLine("• [${ev.timestamp}] Dist=${"%.0f".format(ev.distanceMeters)}m (Radius=${ev.radiusMeters}m) — ${ev.note}")
        }

        pdf.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val outFile = File(reportsDir, "memorelle_doctor_report.pdf")
        FileOutputStream(outFile).use { fos ->
            pdf.writeTo(fos)
        }
        pdf.close()
        return outFile
    }
}
