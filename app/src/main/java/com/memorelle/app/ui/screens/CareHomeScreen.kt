package com.memorelle.app.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.memorelle.app.domain.model.AppLanguage
import com.memorelle.app.domain.model.SuggestionStatus
import com.memorelle.app.ui.MemorelleUiState
import com.memorelle.app.ui.theme.AmberCalm
import com.memorelle.app.ui.theme.PlumPrimary
import com.memorelle.app.ui.theme.RoseSecondary
import com.memorelle.app.ui.theme.SageSuccess

@Composable
fun CareHomeScreen(
    state: MemorelleUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleRoutine: (Long, Boolean) -> Unit,
    onActOnSuggestion: (Long, SuggestionStatus) -> Unit,
    onEnterPatientMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = state.language == lang,
                        onClick = { onSelectLanguage(lang) },
                        label = { Text(lang.label) }
                    )
                }
            }
        }

        // Patient Summary + Patient Mode Entry
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PlumPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Estimated Stage: ${profile.estimatedStage.label} (Caregiver-Confirmed)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFDE68A),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Memorelle supports daily routine, engagement & safety — not medical diagnosis.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onEnterPatientMode,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Switch to PIN-Locked Patient Mode")
                    }
                }
            }
        }

        // Caregiver Approval Queue (Adaptive Rules)
        val pendingSuggestions = state.suggestions.filter { it.status == SuggestionStatus.PENDING }
        if (pendingSuggestions.isNotEmpty()) {
            item {
                Text(
                    text = "Suggested Plan Adjustments (Approval Required)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            items(pendingSuggestions) { sug ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberCalm.copy(alpha = 0.10f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(sug.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Text(sug.explanation, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onActOnSuggestion(sug.id, SuggestionStatus.APPROVED) }) {
                                Text("Approve")
                            }
                            OutlinedButton(onClick = { onActOnSuggestion(sug.id, SuggestionStatus.REJECTED) }) {
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }

        // Daily Routine & Familiar Voice Reminders
        item {
            Text(
                text = "Today's Care Routine",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(state.routines) { item ->
            val localizedTitle = when (state.language) {
                AppLanguage.ENGLISH -> item.titleEn
                AppLanguage.ROMAN_URDU -> item.titleRu
                AppLanguage.URDU -> item.titleUr
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.completedToday,
                        onCheckedChange = { onToggleRoutine(item.id, it) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.timeSlot} • ${item.category.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.completedToday) SageSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = localizedTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (item.hasFamiliarVoiceNote) {
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                color = RoseSecondary.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = RoseSecondary,
                                        modifier = Modifier.height(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = item.voiceNoteLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoseSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
