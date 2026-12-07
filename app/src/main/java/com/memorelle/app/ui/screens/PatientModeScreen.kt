package com.memorelle.app.ui.screens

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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.memorelle.app.domain.model.AppLanguage
import com.memorelle.app.domain.model.GameType
import com.memorelle.app.domain.model.ReminiscenceItem
import com.memorelle.app.domain.model.ReminiscenceType
import com.memorelle.app.ui.theme.AmberCalm
import com.memorelle.app.ui.theme.PlumPrimary
import com.memorelle.app.ui.theme.RoseSecondary
import com.memorelle.app.ui.theme.SageSuccess

@Composable
fun PatientModeScreen(
    patientName: String,
    language: AppLanguage,
    largeTextMode: Boolean,
    gameDifficulties: Map<GameType, Int>,
    reminiscenceItems: List<ReminiscenceItem>,
    expectedPin: String,
    isPinLocked: Boolean,
    onRecordSession: (GameType, Int, Double, Double, Boolean) -> Unit,
    onExitPatientMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableStateOf<GameType?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var activeReminiscenceBanner by remember { mutableStateOf<String?>(null) }

    val titleSize = if (largeTextMode) 24.sp else 20.sp
    val bodySize = if (largeTextMode) 18.sp else 15.sp

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Enter Caregiver PIN") },
            text = {
                Column {
                    Text("Default PIN is $expectedPin", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { pinInput = it; pinError = false },
                        label = { Text("4-Digit PIN") },
                        singleLine = true,
                        isError = pinError
                    )
                    if (pinError) {
                        Text("Incorrect PIN", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pinInput == expectedPin) {
                        showPinDialog = false
                        pinInput = ""
                        onExitPatientMode()
                    } else {
                        pinError = true
                    }
                }) { Text("Unlock") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (activeGame != null) {
        val diff = gameDifficulties[activeGame] ?: 1
        InteractiveGameView(
            gameType = activeGame!!,
            difficultyLevel = diff,
            largeTextMode = largeTextMode,
            onFinish = { acc, avgSec, distress ->
                onRecordSession(activeGame!!, diff, acc, avgSec, distress)
                activeGame = null
            },
            onCancel = { activeGame = null },
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PlumPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val greeting = when (language) {
                            AppLanguage.ENGLISH -> "Assalam-o-Alaikum, $patientName"
                            AppLanguage.ROMAN_URDU -> "Assalam-o-Alaikum, $patientName"
                            AppLanguage.URDU -> "السلام علیکم، $patientName"
                        }
                        Text(greeting, color = Color.White, fontSize = titleSize, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Choose a calm activity or family memory below.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = bodySize
                        )
                    }
                    if (isPinLocked) {
                        OutlinedButton(
                            onClick = { showPinDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = "Unlock")
                            Spacer(Modifier.width(4.dp))
                            Text("Caregiver")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Stage-Matched Activities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        listOf(GameType.FAMILIAR_FACES, GameType.WORD_RECALL, GameType.MEMORY_MATCH).forEach { game ->
            val level = gameDifficulties[game] ?: 1
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(game.label, fontSize = bodySize, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Current Difficulty: Level $level",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = { activeGame = game }) {
                            Text("Play")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Reminiscence & Familiar Comfort",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        activeReminiscenceBanner?.let { banner ->
            item {
                Surface(
                    color = RoseSecondary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = banner,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoseSecondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        reminiscenceItems.forEach { item ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val icon = when (item.type) {
                            ReminiscenceType.PHOTO -> Icons.Default.PhotoLibrary
                            ReminiscenceType.VOICE_NOTE -> Icons.Default.RecordVoiceOver
                            ReminiscenceType.SONG -> Icons.Default.MusicNote
                        }
                        Icon(icon, contentDescription = null, tint = RoseSecondary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = bodySize)
                            Text("${item.familyMemberName} — ${item.caption}", style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedButton(onClick = {
                            activeReminiscenceBanner = "Playing / Viewing: ${item.title} (${item.familyMemberName})"
                        }) {
                            Text("Open")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveGameView(
    gameType: GameType,
    difficultyLevel: Int,
    largeTextMode: Boolean,
    onFinish: (accuracyPct: Double, avgResponseSec: Double, distressFlagged: Boolean) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember(gameType, difficultyLevel) {
        when (gameType) {
            GameType.FAMILIAR_FACES -> listOf(
                Triple("👩 Daughter who visits every morning", "Rija", listOf("Rija", "Sana", "Ayesha", "Hira")),
                Triple("😊 Niece who prepares evening tea", "Hassan", listOf("Hassan", "Umar", "Bilal", "Tariq")),
                Triple("🧒 Grandson who loves cricket", "Umar", listOf("Umar", "Hassan", "Zain", "Ali"))
            )
            GameType.WORD_RECALL -> listOf(
                Triple("☕ Used for morning chai", "Tea Cup", listOf("Tea Cup", "Umbrella", "Hammer", "Shoe")),
                Triple("👓 Helps you read clearly", "Glasses", listOf("Glasses", "Spoon", "Pillow", "Key")),
                Triple("🔑 Opens the front door", "Keys", listOf("Keys", "Comb", "Plate", "Book"))
            )
            else -> listOf(
                Triple("🌸 Match the pair: Rose", "Rose", listOf("Rose", "Clock", "Chair", "Lamp")),
                Triple("🌙 Match the pair: Crescent Moon", "Crescent Moon", listOf("Crescent Moon", "Apple", "Car", "Hat")),
                Triple("🍵 Match the pair: Green Tea", "Green Tea", listOf("Green Tea", "Shoes", "Pen", "Ball"))
            )
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var roundStartMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var totalResponseMs by remember { mutableLongStateOf(0L) }
    var feedback by remember { mutableStateOf<String?>(null) }

    val q = questions[currentIndex]
    val choiceCount = (difficultyLevel + 1).coerceIn(2, 4)
    val options = remember(currentIndex, difficultyLevel) {
        val distractors = q.third.filter { it != q.second }.take(choiceCount - 1)
        (listOf(q.second) + distractors).sorted()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${gameType.label} (Lvl $difficultyLevel)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onCancel) { Text("Back") }
        }

        Text(
            text = "Question ${currentIndex + 1} of ${questions.size}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = q.first,
                fontSize = if (largeTextMode) 22.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(20.dp)
            )
        }

        options.forEach { option ->
            Button(
                onClick = {
                    val elapsed = (System.currentTimeMillis() - roundStartMs).coerceAtLeast(500L)
                    totalResponseMs += elapsed
                    if (option == q.second) {
                        correctCount++
                        feedback = "Great job!"
                    } else {
                        feedback = "That's okay — the answer is ${q.second}."
                    }

                    if (currentIndex + 1 < questions.size) {
                        currentIndex++
                        roundStartMs = System.currentTimeMillis()
                    } else {
                        val acc = (correctCount.toDouble() / questions.size) * 100.0
                        val avgSec = (totalResponseMs / 1000.0) / questions.size
                        onFinish(acc, avgSec, false)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(option, fontSize = if (largeTextMode) 18.sp else 16.sp)
            }
        }

        feedback?.let {
            Text(it, color = SageSuccess, fontWeight = FontWeight.SemiBold)
        }

        Spacer(Modifier.weight(1f))

        OutlinedButton(
            onClick = {
                val acc = if (currentIndex > 0) (correctCount.toDouble() / currentIndex) * 100.0 else 50.0
                onFinish(acc, 12.0, true)
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberCalm),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.SentimentDissatisfied, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Feeling Tired / Need a Break")
        }
    }
}
