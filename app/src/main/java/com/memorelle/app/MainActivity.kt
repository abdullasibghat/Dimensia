package com.memorelle.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.memorelle.app.ui.MemorelleViewModel
import com.memorelle.app.ui.screens.BehaviourLogScreen
import com.memorelle.app.ui.screens.CareHomeScreen
import com.memorelle.app.ui.screens.InsightsProfileScreen
import com.memorelle.app.ui.screens.PatientModeScreen
import com.memorelle.app.ui.screens.SafeZoneScreen
import com.memorelle.app.ui.theme.MemorelleTheme
import com.memorelle.app.ui.theme.PlumPrimary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MemorelleTheme {
                MemorelleApp()
            }
        }
    }
}

private data class MemorelleTab(
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemorelleApp(viewModel: MemorelleViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    if (state.isPatientPinLocked) {
        Scaffold { innerPadding ->
            PatientModeScreen(
                patientName = state.profile.name,
                language = state.language,
                largeTextMode = state.largeTextMode,
                gameDifficulties = state.gameDifficulties,
                reminiscenceItems = state.reminiscenceItems,
                expectedPin = state.profile.patientModePin,
                isPinLocked = true,
                onRecordSession = viewModel::recordGameSession,
                onExitPatientMode = viewModel::exitPatientPinMode,
                modifier = Modifier.padding(innerPadding)
            )
        }
        return
    }

    val tabs = listOf(
        MemorelleTab("Care", Icons.Default.Favorite),
        MemorelleTab("Activities", Icons.Default.Extension),
        MemorelleTab("Logs", Icons.Default.EditNote),
        MemorelleTab("SafeZone", Icons.Default.LocationOn),
        MemorelleTab("Insights", Icons.Default.Insights)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memorelle", fontWeight = FontWeight.Bold) },
                actions = {
                    Text(
                        text = "Aa+",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Switch(
                        checked = state.largeTextMode,
                        onCheckedChange = viewModel::setLargeTextMode
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PlumPrimary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val mod = Modifier.padding(innerPadding)
        when (selectedTab) {
            0 -> CareHomeScreen(
                state = state,
                onSelectLanguage = viewModel::setLanguage,
                onToggleRoutine = viewModel::toggleRoutineItem,
                onActOnSuggestion = viewModel::actOnSuggestion,
                onEnterPatientMode = viewModel::enterPatientPinMode,
                modifier = mod
            )
            1 -> PatientModeScreen(
                patientName = state.profile.name,
                language = state.language,
                largeTextMode = state.largeTextMode,
                gameDifficulties = state.gameDifficulties,
                reminiscenceItems = state.reminiscenceItems,
                expectedPin = state.profile.patientModePin,
                isPinLocked = false,
                onRecordSession = viewModel::recordGameSession,
                onExitPatientMode = {},
                modifier = mod
            )
            2 -> BehaviourLogScreen(
                state = state,
                onLogNote = viewModel::logBehaviourNote,
                onQuickTap = viewModel::logQuickTapBehaviour,
                modifier = mod
            )
            3 -> SafeZoneScreen(
                state = state,
                onUpdateRadius = viewModel::updateSafeZoneRadius,
                onSimulateCheck = viewModel::checkOrSimulateSafeZone,
                modifier = mod
            )
            4 -> InsightsProfileScreen(
                state = state,
                stageQuestions = viewModel.stageEngine.questions,
                onSubmitAssessment = viewModel::submitStageAssessment,
                onConfirmStage = viewModel::confirmEstimatedStage,
                onExtractDocument = viewModel::extractDocumentText,
                onConfirmDocument = viewModel::confirmDocumentFields,
                onAskAssistant = viewModel::askAssistant,
                onUpdateConsent = viewModel::updateConsent,
                onGeneratePdf = viewModel::generateDoctorPdf,
                modifier = mod
            )
        }
    }
}
