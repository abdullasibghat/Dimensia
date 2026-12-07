package com.memorelle.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.memorelle.app.domain.model.AppLanguage
import com.memorelle.app.domain.model.ConsentRecord
import com.memorelle.app.domain.model.EstimatedStage
import com.memorelle.app.domain.model.ExtractedDocumentFields
import com.memorelle.app.domain.model.StageQuestion
import com.memorelle.app.ui.MemorelleUiState
import com.memorelle.app.ui.theme.AlertCrimson
import com.memorelle.app.ui.theme.AmberCalm
import com.memorelle.app.ui.theme.PlumPrimary
import com.memorelle.app.ui.theme.SageSuccess
import java.io.File

@Composable
fun InsightsProfileScreen(
    state: MemorelleUiState,
    stageQuestions: List<StageQuestion>,
    onSubmitAssessment: (Map<Int, Int>) -> Unit,
    onConfirmStage: (EstimatedStage, String) -> Unit,
    onExtractDocument: (String) -> Unit,
    onConfirmDocument: (ExtractedDocumentFields) -> Unit,
    onAskAssistant: (String) -> Unit,
    onUpdateConsent: (ConsentRecord) -> Unit,
    onGeneratePdf: () -> File,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAssessment by remember { mutableStateOf(false) }
    val assessmentAnswers = remember { mutableStateMapOf(1 to 2, 2 to 2, 3 to 2, 4 to 2) }
    var docText by remember {
        mutableStateOf("Diagnosis: Alzheimer's Disease\nStage: Moderate\nMedications: Donepezil 5mg OD, Memantine 10mg\nAvoid: Unsupervised outdoor walking")
    }
    var assistantInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Possible Triggers & Sustained Decline Flag + PDF Report
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Progress Insights & Doctor PDF", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val alertColor = if (state.declineAlert.isFlagged) AlertCrimson else SageSuccess
                    Surface(
                        color = alertColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.declineAlert.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = alertColor,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    state.triggerInsights.forEach { t ->
                        Text("• ${t.summary}", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            val pdfFile = onGeneratePdf()
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                pdfFile
                            )
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Doctor PDF Report"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Generate & Share Doctor PDF Report")
                    }
                }
            }
        }

        // Narrow Caregiver Assistant
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Caregiver Assistant (Guidance Only)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Grounded in ${state.profile.name}'s confirmed profile. Never diagnoses or prescribes.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = assistantInput,
                            onValueChange = { assistantInput = it },
                            placeholder = { Text("Ask e.g. 'How to handle evening agitation?'") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            if (assistantInput.isNotBlank()) {
                                onAskAssistant(assistantInput)
                                assistantInput = ""
                            }
                        }) { Text("Ask") }
                    }
                    state.assistantMessages.take(4).forEach { msg ->
                        Surface(
                            color = if (msg.isUser) PlumPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (msg.isUser) "You: ${msg.text}" else msg.text,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                msg.groundingNote?.let {
                                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Stage Assessment Questionnaire
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Stage Assessment Questionnaire", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Last assessed: ${state.profile.lastAssessmentDate}", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(onClick = { showAssessment = !showAssessment }) {
                            Text(if (showAssessment) "Hide" else "Reassess")
                        }
                    }
                    if (showAssessment) {
                        stageQuestions.forEach { q ->
                            val prompt = when (state.language) {
                                AppLanguage.ENGLISH -> q.promptEn
                                AppLanguage.ROMAN_URDU -> q.promptRu
                                AppLanguage.URDU -> q.promptUr
                            }
                            Text(prompt, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            q.options.forEach { (label, score) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = assessmentAnswers[q.id] == score,
                                        onClick = { assessmentAnswers[q.id] = score }
                                    )
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Button(
                            onClick = { onSubmitAssessment(assessmentAnswers.toMap()) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Compute Estimated Stage") }
                    }
                    state.pendingAssessment?.let { res ->
                        Surface(
                            color = AmberCalm.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Suggested: ${res.suggestedStage.label}", fontWeight = FontWeight.Bold)
                                Text(res.rationale, style = MaterialTheme.typography.labelSmall)
                                Button(onClick = { onConfirmStage(res.suggestedStage, res.assessedAt) }) {
                                    Text("Confirm & Update Profile")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Document Extraction (with Caregiver Confirmation)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Prescription / Doctor Note Extraction", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = docText,
                        onValueChange = { docText = it },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { onExtractDocument(docText) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Extract Fields (Requires Confirmation)") }

                    state.pendingDocumentFields?.let { fields ->
                        Text("Confirm Extracted Medications: ${fields.medications}", style = MaterialTheme.typography.bodySmall)
                        Text("Confirm Activity Limits: ${fields.activityLimits}", style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { onConfirmDocument(fields.copy(confirmedByCaregiver = true)) }) {
                            Text("Confirm & Save to Profile")
                        }
                    }
                }
            }
        }

        // Consent & Family Co-Caregivers
        item {
            val c = state.consent
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Consent (${c.version}) & Co-Caregivers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    ConsentRow("Photos & Reminiscence", c.photosConsent) {
                        onUpdateConsent(c.copy(photosConsent = it))
                    }
                    ConsentRow("Familiar Voice Reminders", c.voiceConsent) {
                        onUpdateConsent(c.copy(voiceConsent = it))
                    }
                    ConsentRow("Safe-Zone Location", c.locationConsent) {
                        onUpdateConsent(c.copy(locationConsent = it))
                    }
                    ConsentRow("Optional AI Text Processing", c.aiProcessingConsent) {
                        onUpdateConsent(c.copy(aiProcessingConsent = it))
                    }
                    Spacer(Modifier.height(6.dp))
                    state.coCaregivers.forEach { member ->
                        Text(
                            text = "• ${member.name} (${member.relation}) — ${member.role.label}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsentRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
