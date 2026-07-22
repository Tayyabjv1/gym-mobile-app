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
import com.example.data.local.MealLogEntity
import com.example.ui.GymViewModel
import com.example.ui.components.MacroRingChart
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun EatingHabitsScreen(
    viewModel: GymViewModel,
    modifier: Modifier = Modifier
) {
    val mealLogs by viewModel.mealLogs.collectAsState()
    val dietPlan by viewModel.dietPlan.collectAsState()
    val isAnalyzing by viewModel.isAnalyzingMeal.collectAsState()

    var showLogDialog by remember { mutableStateOf(false) }

    val totalCaloriesLogged = mealLogs.sumOf { it.calories }
    val totalProteinLogged = mealLogs.sumOf { it.proteinG }
    val totalCarbsLogged = mealLogs.sumOf { it.carbsG }
    val totalFatsLogged = mealLogs.sumOf { it.fatsG }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Hero Header & AI Coach
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("eating_habits_hero"),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(24.dp),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = Brush.linearGradient(listOf(WarmAmber.copy(alpha = 0.5f), NeonLime.copy(alpha = 0.5f)))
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
                                text = "Eating Habits & Meal Logger",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "AI Nutritionist evaluates macros & habit quality",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = WarmAmber)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MacroRingChart(
                            caloriesCurrent = totalCaloriesLogged,
                            caloriesTarget = dietPlan?.targetCalories ?: 2200,
                            proteinCurrent = totalProteinLogged,
                            proteinTarget = dietPlan?.targetProteinG ?: 160,
                            carbsCurrent = totalCarbsLogged,
                            carbsTarget = dietPlan?.targetCarbsG ?: 200,
                            fatsCurrent = totalFatsLogged,
                            fatsTarget = dietPlan?.targetFatsG ?: 65,
                            modifier = Modifier.size(130.dp)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showLogDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = WarmAmber, contentColor = Color.White),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("log_meal_habit_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log Meal / Habit", fontWeight = FontWeight.Bold)
                            }

                            Text(
                                text = "${mealLogs.size} meals logged today",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Meal Logs Timeline Header
        item {
            Text(
                text = "Meal Logs & Habit Feedback (${mealLogs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        if (mealLogs.isEmpty()) {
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
                        Icon(Icons.Default.Fastfood, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "No meals logged today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(text = "Tap 'Log Meal / Habit' to get instant Gemini AI macro estimates and habit feedback.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        } else {
            items(mealLogs.sortedByDescending { it.dateMillis }) { log ->
                MealLogRow(
                    log = log,
                    onDelete = { viewModel.deleteMealLog(log.id) }
                )
            }
        }
    }

    if (showLogDialog) {
        var foodInput by remember { mutableStateOf("") }
        var selectedMealType by remember { mutableStateOf("Lunch") }
        val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")

        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = { Text("Log Meal / Eating Habit", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Meal Category:", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        mealTypes.forEach { type ->
                            FilterChip(
                                selected = type == selectedMealType,
                                onClick = { selectedMealType = type },
                                label = { Text(type, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WarmAmber,
                                    selectedLabelColor = Color.White,
                                    containerColor = DarkSurfaceVariant,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = foodInput,
                        onValueChange = { foodInput = it },
                        label = { Text("Describe what you ate (e.g., 2 eggs, avocado toast & black coffee)") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WarmAmber,
                            unfocusedBorderColor = DarkSurfaceBorder,
                            focusedLabelColor = WarmAmber
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialog_meal_description_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (foodInput.isNotBlank()) {
                            viewModel.logMeal(foodInput, selectedMealType)
                            showLogDialog = false
                        }
                    },
                    enabled = !isAnalyzing,
                    colors = ButtonDefaults.buttonColors(containerColor = WarmAmber, contentColor = Color.White),
                    modifier = Modifier.testTag("dialog_save_meal_button")
                ) {
                    if (isAnalyzing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Analyze & Save")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@Composable
fun MealLogRow(
    log: MealLogEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("meal_log_${log.id}"),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(DarkSurfaceBorder, Color.Transparent)))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = WarmAmber.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = log.mealType,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val dateFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                    Text(
                        text = dateFormat.format(Date(log.dateMillis)),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Surface(
                    color = NeonLime.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Score ${log.habitScore}/10",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NeonLime,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = log.foodDescription,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Est. ${log.calories} kcal", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = NeonLime)
                Text(text = "P: ${log.proteinG}g", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                Text(text = "C: ${log.carbsG}g", style = MaterialTheme.typography.labelSmall, color = WarmAmber)
                Text(text = "F: ${log.fatsG}g", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }

            if (log.aiAdvice.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = log.aiAdvice, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}
