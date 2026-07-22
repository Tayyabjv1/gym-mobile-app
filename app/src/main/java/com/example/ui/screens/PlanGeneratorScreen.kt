package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfile
import com.example.ui.GymViewModel
import com.example.ui.components.ExerciseCard
import com.example.ui.components.MealItemCard
import com.example.ui.components.UserSettingsDialog
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanGeneratorScreen(
    viewModel: GymViewModel,
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val activePlan by viewModel.activePlan.collectAsState()
    val workoutDays by viewModel.workoutDays.collectAsState()
    val selectedDayId by viewModel.selectedDayId.collectAsState()
    val exercises by viewModel.exercisesForDay.collectAsState()
    val dietPlan by viewModel.dietPlan.collectAsState()
    val mealItems by viewModel.mealPlanItems.collectAsState()
    val isGenerating by viewModel.isGeneratingPlan.collectAsState()
    val equipmentList by viewModel.equipmentList.collectAsState()

    var selectedGoal by remember { mutableStateOf(userProfile.goal) }
    var selectedLevel by remember { mutableStateOf("Intermediate") }
    var selectedDays by remember { mutableStateOf(4) }
    var selectedDiet by remember { mutableStateOf("High Protein") }

    var selectedTab by remember { mutableStateOf(0) } // 0 = Workout Split, 1 = Diet Plan
    var selectedDietDayNumber by remember { mutableStateOf(1) }

    // Collapse config panel by default if a plan is already active, to make room for workout content
    var isConfigExpanded by remember { mutableStateOf(activePlan == null) }

    val goals = listOf(
        "Muscle Building & Strength",
        "Fat Loss & Toning",
        "Endurance & Athleticism",
        "General Fitness & Health"
    )
    val levels = listOf("Beginner", "Intermediate", "Advanced")
    val dayOptions = listOf(3, 4, 5, 6)
    val diets = listOf("High Protein", "Balanced", "Keto", "Vegetarian", "Vegan")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        val maxWidth = maxWidth

        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Header & Collapsible Form Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plan_generator_config_card"),
                        colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
                        shape = RoundedCornerShape(24.dp),
                        border = CardDefaults.outlinedCardBorder().copy(
                            brush = Brush.linearGradient(listOf(VibrantOrange.copy(alpha = 0.5f), RoyalBlue.copy(alpha = 0.5f)))
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Top Row: Engine Title & Expand/Settings Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Gemini Plan Engine",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CrispWhite
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${userProfile.name} • ${userProfile.effectiveModel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Toggle Expand/Collapse Form
                                    IconButton(
                                        onClick = { isConfigExpanded = !isConfigExpanded },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SlateBorder)
                                    ) {
                                        Icon(
                                            imageVector = if (isConfigExpanded) Icons.Default.ExpandLess else Icons.Default.Tune,
                                            contentDescription = if (isConfigExpanded) "Collapse Setup Form" else "Expand Setup Form",
                                            tint = VibrantOrange
                                        )
                                    }

                                    // Open Settings Screen
                                    IconButton(
                                        onClick = onNavigateToSettings,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DarkBackground)
                                    ) {
                                        Icon(Icons.Default.Settings, contentDescription = "Edit Member Settings", tint = CrispWhite)
                                    }
                                }
                            }

                            // Active Plan Summary Banner (if collapsed)
                            if (!isConfigExpanded && activePlan != null) {
                                Surface(
                                    color = DarkBackground.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isConfigExpanded = true }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = activePlan?.title ?: "Active Workout Plan",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = CrispWhite
                                            )
                                            Text(
                                                text = "Based on ${equipmentList.size} machines • Tap to re-configure options",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextLightSecondary
                                            )
                                        }
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            // Full Configuration Parameters (Responsive FlowRows)
                            AnimatedVisibility(
                                visible = isConfigExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Divider(color = SlateBorder)

                                    // Member Profile Summary Strip
                                    Surface(
                                        color = DarkBackground.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "${userProfile.name} (${userProfile.age} yrs)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CrispWhite
                                                )
                                                Text(
                                                    text = "Height: ${userProfile.heightCm.toInt()} cm • Weight: ${userProfile.weightKg} kg",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextLightSecondary
                                                )
                                            }

                                            Surface(
                                                color = RoyalBlue.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = "${equipmentList.size} Machines Registered",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = RoyalBlue,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Goal Selector (Responsive FlowRow)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Primary Fitness Goal",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TextLightSecondary
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            goals.forEach { goal ->
                                                val isSelected = goal == selectedGoal
                                                FilterChip(
                                                    selected = isSelected,
                                                    onClick = { selectedGoal = goal },
                                                    label = { Text(goal, style = MaterialTheme.typography.labelSmall) },
                                                    leadingIcon = {
                                                        if (isSelected) {
                                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        }
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = VibrantOrange,
                                                        selectedLabelColor = CrispWhite,
                                                        containerColor = DarkBackground,
                                                        labelColor = TextLightSecondary
                                                    ),
                                                    border = FilterChipDefaults.filterChipBorder(
                                                        borderColor = if (isSelected) VibrantOrange else SlateBorder,
                                                        enabled = true,
                                                        selected = isSelected
                                                    ),
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.testTag("goal_chip_$goal")
                                                )
                                            }
                                        }
                                    }

                                    // Level & Days/Week (Responsive FlowRows)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Level Selector
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Experience Level",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = TextLightSecondary
                                            )
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                levels.forEach { level ->
                                                    val isSelected = level == selectedLevel
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { selectedLevel = level },
                                                        label = { Text(level, style = MaterialTheme.typography.labelSmall) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = RoyalBlue,
                                                            selectedLabelColor = CrispWhite,
                                                            containerColor = DarkBackground,
                                                            labelColor = TextLightSecondary
                                                        ),
                                                        border = FilterChipDefaults.filterChipBorder(
                                                            borderColor = if (isSelected) RoyalBlue else SlateBorder,
                                                            enabled = true,
                                                            selected = isSelected
                                                        ),
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Days / Week Selector
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Training Split",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = TextLightSecondary
                                            )
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                dayOptions.forEach { days ->
                                                    val isSelected = days == selectedDays
                                                    FilterChip(
                                                        selected = isSelected,
                                                        onClick = { selectedDays = days },
                                                        label = { Text("$days Days", style = MaterialTheme.typography.labelSmall) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = VibrantOrange,
                                                            selectedLabelColor = CrispWhite,
                                                            containerColor = DarkBackground,
                                                            labelColor = TextLightSecondary
                                                        ),
                                                        border = FilterChipDefaults.filterChipBorder(
                                                            borderColor = if (isSelected) VibrantOrange else SlateBorder,
                                                            enabled = true,
                                                            selected = isSelected
                                                        ),
                                                        shape = RoundedCornerShape(10.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Dietary Preference Selector
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "Dietary Preference",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TextLightSecondary
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            diets.forEach { diet ->
                                                val isSelected = diet == selectedDiet
                                                FilterChip(
                                                    selected = isSelected,
                                                    onClick = { selectedDiet = diet },
                                                    label = { Text(diet, style = MaterialTheme.typography.labelSmall) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = RoyalBlue,
                                                        selectedLabelColor = CrispWhite,
                                                        containerColor = DarkBackground,
                                                        labelColor = TextLightSecondary
                                                    ),
                                                    border = FilterChipDefaults.filterChipBorder(
                                                        borderColor = if (isSelected) RoyalBlue else SlateBorder,
                                                        enabled = true,
                                                        selected = isSelected
                                                    ),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Generate Plan Action Button
                                    Button(
                                        onClick = {
                                            viewModel.generateWeeklyPlan(
                                                goal = selectedGoal,
                                                fitnessLevel = selectedLevel,
                                                daysPerWeek = selectedDays,
                                                dietPreference = selectedDiet
                                            )
                                            isConfigExpanded = false
                                        },
                                        enabled = !isGenerating,
                                        colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange, contentColor = CrispWhite),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("generate_weekly_plan_button")
                                    ) {
                                        if (isGenerating) {
                                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = CrispWhite, strokeWidth = 2.5.dp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text("Building Personalized Plan...", fontWeight = FontWeight.Bold)
                                        } else {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Generate AI Workout & Diet Plan", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab Switcher: Workout Split vs Weekly Diet Plan
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SlateDarkCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = SlateDarkCard,
                            contentColor = VibrantOrange,
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                    color = if (selectedTab == 0) VibrantOrange else RoyalBlue,
                                    height = 3.dp
                                )
                            }
                        ) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Workout (${workoutDays.size} Days)", fontWeight = FontWeight.Bold)
                                    }
                                },
                                modifier = Modifier.testTag("tab_workout_split")
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Diet Plan", fontWeight = FontWeight.Bold)
                                    }
                                },
                                modifier = Modifier.testTag("tab_diet_plan")
                            )
                        }
                    }
                }

                // TAB 0: WORKOUT SPLIT CONTENT
                if (selectedTab == 0) {
                    item {
                        if (workoutDays.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Select Training Day:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextLightSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    workoutDays.forEach { day ->
                                        val isSelected = day.id == selectedDayId
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.selectWorkoutDay(day.id) },
                                            label = { Text(day.dayName, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = VibrantOrange,
                                                selectedLabelColor = CrispWhite,
                                                containerColor = SlateDarkCard,
                                                labelColor = TextLightSecondary
                                            ),
                                            border = FilterChipDefaults.filterChipBorder(
                                                borderColor = if (isSelected) VibrantOrange else SlateBorder,
                                                enabled = true,
                                                selected = isSelected
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (exercises.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(40.dp))
                                    Text(
                                        text = "No Workout Generated Yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CrispWhite
                                    )
                                    Text(
                                        text = "Expand the parameters panel above and tap 'Generate AI Workout & Diet Plan'.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextLightSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(exercises) { exercise ->
                            ExerciseCard(
                                exercise = exercise,
                                onToggleCompleted = { viewModel.toggleExerciseCompleted(exercise.id, exercise.isCompleted) }
                            )
                        }
                    }
                }

                // TAB 1: WEEKLY DIET PLAN CONTENT
                if (selectedTab == 1) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            // Macro Target Summary Banner
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
                                shape = RoundedCornerShape(20.dp),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = Brush.linearGradient(listOf(RoyalBlue.copy(alpha = 0.5f), SlateBorder))
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Restaurant, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Target Daily Nutrition",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = CrispWhite
                                            )
                                        }
                                        Surface(
                                            color = RoyalBlue.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = "${userProfile.weightKg} kg Target",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = RoyalBlue,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        TargetMacroBadge("Calories", "${dietPlan?.targetCalories ?: 2200} kcal", VibrantOrange)
                                        TargetMacroBadge("Protein", "${dietPlan?.targetProteinG ?: 160}g", RoyalBlue)
                                        TargetMacroBadge("Carbs", "${dietPlan?.targetCarbsG ?: 200}g", CrispWhite)
                                        TargetMacroBadge("Fats", "${dietPlan?.targetFatsG ?: 65}g", TextLightSecondary)
                                    }

                                    if (!dietPlan?.adviceNotes.isNullOrEmpty()) {
                                        Divider(color = SlateBorder)
                                        Row(verticalAlignment = Alignment.Top) {
                                            Icon(Icons.Default.TipsAndUpdates, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Coach Tip: ${dietPlan?.adviceNotes}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CrispWhite.copy(alpha = 0.9f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Day Filter Chips
                            Text(
                                text = "Select Meal Day:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextLightSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                (1..7).forEach { dayNum ->
                                    val isSelected = dayNum == selectedDietDayNumber
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedDietDayNumber = dayNum },
                                        label = { Text("Day $dayNum", fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = RoyalBlue,
                                            selectedLabelColor = CrispWhite,
                                            containerColor = SlateDarkCard,
                                            labelColor = TextLightSecondary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            borderColor = if (isSelected) RoyalBlue else SlateBorder,
                                            enabled = true,
                                            selected = isSelected
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    val filteredMeals = mealItems.filter { it.dayOfWeekNumber == selectedDietDayNumber }

                    if (filteredMeals.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Flatware, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(40.dp))
                                    Text(
                                        text = "No Meal Plan for Day $selectedDietDayNumber",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = CrispWhite
                                    )
                                    Text(
                                        text = "Generate a new AI plan above to build your daily macro-aligned meal guide.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextLightSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredMeals) { meal ->
                            MealItemCard(
                                meal = meal,
                                onToggleCompleted = { viewModel.toggleMealCompleted(meal.id, meal.isCompleted) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TargetMacroBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextLightMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = color)
    }
}
