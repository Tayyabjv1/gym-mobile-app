package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.WeightLogEntity
import com.example.ui.GymViewModel
import com.example.ui.components.BentoStatisticsBarChart
import com.example.ui.components.Weight30DayLineChartCard
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WeightTrackerScreen(
    viewModel: GymViewModel,
    modifier: Modifier = Modifier
) {
    val weightLogs by viewModel.weightLogs.collectAsState()
    val latestWeight by viewModel.latestWeight.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SlateDarkBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Hero Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("weight_tracker_hero"),
                colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
                shape = RoundedCornerShape(28.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(listOf(VibrantOrange.copy(alpha = 0.5f), RoyalBlue.copy(alpha = 0.5f)))
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Weight Tracker",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = CrispWhite
                            )
                            Text(
                                text = "Track body composition progress over time",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLightSecondary
                            )
                        }

                        Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = VibrantOrange)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Current Weight", style = MaterialTheme.typography.labelMedium, color = TextLightMuted)
                            Text(
                                text = if (latestWeight != null) String.format("%.1f kg", latestWeight!!.weightKg) else "-- kg",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = CrispWhite
                            )
                        }

                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange, contentColor = CrispWhite),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("add_weight_entry_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log Weight", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 30-Day Weight Line Chart Visualization
        item {
            Weight30DayLineChartCard(logs = weightLogs)
        }

        // Bento Statistics Bar Chart
        item {
            BentoStatisticsBarChart(logs = weightLogs)
        }

        // Weight Logs List Header
        item {
            Text(
                text = "Recorded Entries (${weightLogs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextLightPrimary
            )
        }

        if (weightLogs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No weight records logged yet. Tap 'Log Weight' to start tracking.", color = TextLightSecondary)
                }
            }
        } else {
            items(weightLogs.sortedByDescending { it.dateMillis }) { log ->
                WeightLogRow(
                    log = log,
                    onDelete = { viewModel.deleteWeightLog(log.id) }
                )
            }
        }
    }

    if (showAddDialog) {
        var weightInput by remember { mutableStateOf("") }
        var noteInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Log Weight", color = TextLightPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VibrantOrange,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = VibrantOrange,
                            focusedTextColor = CrispWhite,
                            unfocusedTextColor = CrispWhite
                        ),
                        modifier = Modifier.testTag("dialog_weight_input_field")
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note (e.g., Morning, Post Workout)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VibrantOrange,
                            unfocusedBorderColor = SlateBorder,
                            focusedLabelColor = VibrantOrange,
                            focusedTextColor = CrispWhite,
                            unfocusedTextColor = CrispWhite
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val weight = weightInput.toDoubleOrNull()
                        if (weight != null && weight > 0) {
                            viewModel.logWeight(weight, noteInput.ifBlank { null })
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange, contentColor = CrispWhite),
                    modifier = Modifier.testTag("dialog_save_weight_confirm")
                ) {
                    Text("Save Entry", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = TextLightMuted)
                }
            },
            containerColor = SlateDarkCard
        )
    }
}

@Composable
fun WeightLogRow(
    log: WeightLogEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("weight_log_${log.id}"),
        colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
        shape = RoundedCornerShape(20.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SlateBorder, Color.Transparent)))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                val dateFormat = SimpleDateFormat("EEE, MMM d, yyyy • h:mm a", Locale.getDefault())
                Text(
                    text = String.format("%.1f kg", log.weightKg),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextLightPrimary
                )
                Text(
                    text = dateFormat.format(Date(log.dateMillis)),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLightSecondary
                )
                if (!log.note.isNullOrEmpty()) {
                    Text(
                        text = "Note: ${log.note}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoyalBlue
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete weight record", tint = TextLightMuted)
            }
        }
    }
}

