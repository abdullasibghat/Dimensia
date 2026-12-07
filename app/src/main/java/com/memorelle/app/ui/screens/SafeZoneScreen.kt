package com.memorelle.app.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.memorelle.app.ui.MemorelleUiState
import com.memorelle.app.ui.theme.AlertCrimson
import com.memorelle.app.ui.theme.AmberCalm
import com.memorelle.app.ui.theme.SageSuccess

@Composable
fun SafeZoneScreen(
    state: MemorelleUiState,
    onUpdateRadius: (Int, Boolean) -> Unit,
    onSimulateCheck: (Double, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = state.safeZoneConfig
    var permissionGranted by remember { mutableStateOf(false) }
    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        permissionGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Safe Zone (${cfg.locationName})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Center: ${"%.4f".format(cfg.centerLat)}, ${"%.4f".format(cfg.centerLng)} • Radius: ${cfg.radiusMeters}m",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = cfg.isActive,
                            onCheckedChange = { onUpdateRadius(cfg.radiusMeters, it) }
                        )
                    }

                    Text("Set Safe Zone Radius (meters):", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(50, 100, 150, 300, 500).forEach { r ->
                            FilterChip(
                                selected = cfg.radiusMeters == r,
                                onClick = { onUpdateRadius(r, cfg.isActive) },
                                label = { Text("${r}m") }
                            )
                        }
                    }

                    Surface(
                        color = AmberCalm.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Reliability Note: Safe-zone alerts assume the patient carries a charged phone with GPS/location enabled.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                permLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (permissionGranted) "GPS Ready" else "Enable GPS")
                        }
                        OutlinedButton(
                            onClick = { onSimulateCheck(45.0, "Courtyard walk") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Test Inside (45m)")
                        }
                    }

                    Button(
                        onClick = { onSimulateCheck(cfg.radiusMeters + 90.0, "Simulated wandering beyond boundary") },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simulate Wandering Alert (+${cfg.radiusMeters + 90}m)")
                    }
                }
            }
        }

        item {
            Text(
                text = "Safe-Zone Event Log (${state.safeZoneEvents.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        items(state.safeZoneEvents) { ev ->
            val color = if (ev.isOutside) AlertCrimson else SageSuccess
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = ev.note,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                    Text(
                        text = "Distance: ${"%.1f".format(ev.distanceMeters)}m (limit ${ev.radiusMeters}m) • Delay: ${ev.alertDelayMs}ms • Battery: ${ev.batteryLevelPct}%",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = ev.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
