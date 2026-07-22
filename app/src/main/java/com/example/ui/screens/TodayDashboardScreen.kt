package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GymViewModel
import com.example.ui.components.BentoProfileHeader
import com.example.ui.components.ExerciseCard
import com.example.ui.components.MacroRingChart
import com.example.ui.components.MealItemCard
import com.example.ui.components.UserSettingsDialog
import com.example.ui.theme.*

@Composable
fun TodayDashboardScreen(
    viewModel: GymViewModel,
    onNavigateToScan: () -> Unit,
    onNavigateToPlan: () -> Unit,
    onNavigateToWeight: () -> Unit,
    onNavigateToDiet: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val activePlan by viewModel.activePlan.collectAsState()
    val workoutDays by viewModel.workoutDays.collectAsState()
    val selectedDayId by viewModel.selectedDayId.collectAsState()
    val exercises by viewModel.exercisesForDay.collectAsState()
    val equipmentList by viewModel.equipmentList.collectAsState()
    val latestWeight by viewModel.latestWeight.collectAsState()
    val dietPlan by viewModel.dietPlan.collectAsState()
    val mealItems by viewModel.mealPlanItems.collectAsState()

    var showWeightDialog by remember { mutableStateOf(false) }

    val completedExercises = exercises.count { it.isCompleted }
    val totalExercises = exercises.size
    val workoutProgress = if (totalExercises > 0) completedExercises.toFloat() / totalExercises else 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Profile & Level Header
        item {
            BentoProfileHeader(
                userName = userProfile.name,
                userAge = userProfile.age,
                userHeightCm = userProfile.heightCm,
                userWeightKg = latestWeight?.weightKg ?: userProfile.weightKg,
                userGoal = userProfile.goal,
                streakDays = if (completedExercises > 0) 1 else 0,
                completedExercises = completedExercises,
                machinesCount = equipmentList.size,
                onSettingsClick = onNavigateToSettings
            )
        }

        // Statistics & Charts on Top (Nutrition Overview)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nutrition & Diet Plan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    TextButton(onClick = onNavigateToDiet) {
                        Text("Log Habits", color = ElectricCyan)
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(20.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(DarkSurfaceBorder, Color.Transparent)))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MacroRingChart(
                            caloriesCurrent = mealItems.filter { it.isCompleted }.sumOf { it.calories },
                            caloriesTarget = dietPlan?.targetCalories ?: 2200,
                            proteinCurrent = mealItems.filter { it.isCompleted }.sumOf { it.proteinG },
                            proteinTarget = dietPlan?.targetProteinG ?: 160,
                            carbsCurrent = mealItems.filter { it.isCompleted }.sumOf { it.carbsG },
                            carbsTarget = dietPlan?.targetCarbsG ?: 200,
                            fatsCurrent = mealItems.filter { it.isCompleted }.sumOf { it.fatsG },
                            fatsTarget = dietPlan?.targetFatsG ?: 65
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MacroLegendItem("Calories", "${dietPlan?.targetCalories ?: 2200} kcal", NeonLime)
                            MacroLegendItem("Protein", "${dietPlan?.targetProteinG ?: 160}g", ElectricCyan)
                            MacroLegendItem("Carbs", "${dietPlan?.targetCarbsG ?: 200}g", WarmAmber)
                            MacroLegendItem("Fats", "${dietPlan?.targetFatsG ?: 65}g", TextSecondary)
                        }
                    }
                }
            }
        }

        // Quick Stats Row (Current Weight & Gym Machines)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Weight Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToWeight() }
                        .testTag("dashboard_weight_card"),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(20.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(DarkSurfaceBorder, Color.Transparent)))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = ElectricCyan)
                            IconButton(
                                onClick = { showWeightDialog = true },
                                modifier = Modifier.size(24.dp).testTag("quick_add_weight_button")
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = "Add Weight", tint = ElectricCyan)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (latestWeight != null) String.format("%.1f kg", latestWeight!!.weightKg) else "-- kg",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Current Weight",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }

                // Equipment Badge Card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToScan() }
                        .testTag("dashboard_equipment_badge"),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(20.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(DarkSurfaceBorder, Color.Transparent)))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = NeonLime)
                            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${equipmentList.size}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Gym Machines",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Today's Optimal Machine Routine (Appears right after Current Weight & Gym Machine)
        item {
            val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
            val timeOfDay = when (currentHour) {
                in 5..11 -> "Morning Workout"
                in 12..16 -> "Afternoon Workout"
                in 17..21 -> "Evening Workout"
                else -> "Night Session"
            }
            val consumedProtein = mealItems.filter { it.isCompleted }.sumOf { it.proteinG }
            val weightText = if (latestWeight != null) "${latestWeight!!.weightKg} kg" else "Not logged"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("today_machine_recommendation_card"),
                colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
                shape = RoundedCornerShape(24.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(listOf(RoyalBlue.copy(alpha = 0.6f), VibrantOrange.copy(alpha = 0.6f)))
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Optimal Machine Route",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = CrispWhite
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = RoyalBlue.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = timeOfDay,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            OutlinedButton(
                                onClick = onNavigateToPlan,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite),
                                border = ButtonDefaults.outlinedButtonBorder().copy(brush = Brush.linearGradient(listOf(VibrantOrange, RoyalBlue))),
                                modifier = Modifier.testTag("today_ai_plan_button")
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("AI Plan", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text(
                        text = "Calculated from your ${equipmentList.size} registered machines, $weightText body weight, and $consumedProtein g protein logged.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextLightSecondary
                    )

                    if (exercises.isNotEmpty()) {
                        Surface(
                            color = DarkBackground.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Primary Machine: ${exercises.firstOrNull()?.equipmentName ?: "Gym Machine"}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CrispWhite
                                    )
                                }
                                Text(
                                    text = "Targeting ${exercises.firstOrNull()?.targetMuscle ?: "Muscles"} with ${exercises.firstOrNull()?.sets ?: 4} sets (${exercises.firstOrNull()?.reps ?: "10-12 reps"}).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextLightSecondary
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = DarkBackground.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Tap 'AI Plan' to generate your customized workout routine.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrispWhite.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Today's Gym Workout Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Today's Gym Workout",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        if (workoutDays.isNotEmpty()) {
                            Text(
                                text = "$completedExercises of $totalExercises exercises completed",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    TextButton(onClick = onNavigateToPlan) {
                        Text("AI Plan", color = ElectricCyan)
                    }
                }

                // Day Selector Chips
                if (workoutDays.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(workoutDays) { day ->
                            val isSelected = day.id == selectedDayId
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectWorkoutDay(day.id) },
                                label = { Text(day.dayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonLime,
                                    selectedLabelColor = Color.White,
                                    containerColor = DarkSurface,
                                    labelColor = TextSecondary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("day_chip_${day.id}")
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { workoutProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = NeonLime,
                        trackColor = DarkSurfaceVariant
                    )
                }
            }
        }

        // Workout Items for Selected Day
        if (exercises.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No exercises scheduled for this day.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onNavigateToPlan,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = Color.White)
                        ) {
                            Text("Go to AI Plan")
                        }
                    }
                }
            }
        } else {
            itemsIndexed(exercises) { index, exercise ->
                ExerciseCard(
                    exercise = exercise,
                    index = index,
                    onToggleCompleted = { viewModel.toggleExerciseCompleted(exercise.id, exercise.isCompleted) }
                )
            }
        }
    }

    // Quick Add Weight Dialog
    if (showWeightDialog) {
        var weightInput by remember { mutableStateOf("") }
        var noteInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            title = { Text("Log Today's Weight", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedLabelColor = ElectricCyan
                        ),
                        modifier = Modifier.testTag("dialog_weight_input")
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("Note (e.g. morning, post workout)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedLabelColor = ElectricCyan
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val weight = weightInput.toDoubleOrNull()
                        if (weight != null && weight > 0) {
                            viewModel.logWeight(weight, noteInput)
                            showWeightDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.White),
                    modifier = Modifier.testTag("dialog_save_weight_button")
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@Composable
fun MacroLegendItem(label: String, target: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(text = target, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}
