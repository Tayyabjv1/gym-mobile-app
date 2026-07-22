package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfile
import com.example.ui.GymViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: GymViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentProfile by viewModel.userProfile.collectAsState()

    var name by remember(currentProfile) { mutableStateOf(currentProfile.name) }
    var ageText by remember(currentProfile) { mutableStateOf(currentProfile.age.toString()) }
    var heightText by remember(currentProfile) { mutableStateOf(currentProfile.heightCm.toString()) }
    var weightText by remember(currentProfile) { mutableStateOf(currentProfile.weightKg.toString()) }
    var selectedGoal by remember(currentProfile) { mutableStateOf(currentProfile.goal) }
    var customApiKey by remember(currentProfile) { mutableStateOf(currentProfile.customApiKey) }
    var apiKeyVisible by remember { mutableStateOf(false) }
    var selectedModel by remember(currentProfile) { mutableStateOf(currentProfile.selectedModel) }

    val goalOptions = listOf(
        "Muscle Building & Strength",
        "Fat Loss & Toning",
        "Endurance & Athleticism",
        "General Fitness & Health"
    )

    val modelOptions = listOf(
        "gemini-3.0-flash-preview",
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-1.5-flash",
        "gemini-1.5-pro"
    )

    fun saveChanges() {
        val parsedAge = ageText.toIntOrNull() ?: currentProfile.age
        val parsedHeight = heightText.toDoubleOrNull() ?: currentProfile.heightCm
        val parsedWeight = weightText.toDoubleOrNull() ?: currentProfile.weightKg

        val updated = currentProfile.copy(
            name = name.ifBlank { "Gym Member" },
            age = parsedAge,
            heightCm = parsedHeight,
            weightKg = parsedWeight,
            goal = selectedGoal,
            customApiKey = customApiKey.trim(),
            selectedModel = selectedModel
        )
        viewModel.saveUserProfile(updated)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top Bar Navigation Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SlateDarkCard)
                                .testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = CrispWhite
                            )
                        }

                        Column {
                            Text(
                                text = "Member Profile & AI Settings",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = CrispWhite
                            )
                            Text(
                                text = "Manage body metrics and Gemini AI parameters",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLightSecondary
                            )
                        }
                    }

                    Button(
                        onClick = {
                            saveChanges()
                            onBackClick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange, contentColor = CrispWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("save_settings_top_button")
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // SECTION 1: Member Personal Details Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("member_profile_settings_card"),
                    colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
                    shape = RoundedCornerShape(24.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(listOf(RoyalBlue.copy(alpha = 0.5f), SlateBorder))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Badge, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Personal Member Information",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite
                            )
                        }

                        // Name Field
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Member Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = RoyalBlue) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = VibrantOrange,
                                unfocusedBorderColor = SlateBorder,
                                focusedTextColor = CrispWhite,
                                unfocusedTextColor = CrispWhite,
                                focusedLabelColor = VibrantOrange,
                                unfocusedLabelColor = TextLightMuted
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("setting_name_input")
                        )

                        // Age, Height, Weight Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it },
                                label = { Text("Age (yrs)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VibrantOrange,
                                    unfocusedBorderColor = SlateBorder,
                                    focusedTextColor = CrispWhite,
                                    unfocusedTextColor = CrispWhite,
                                    focusedLabelColor = VibrantOrange,
                                    unfocusedLabelColor = TextLightMuted
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("setting_age_input")
                            )

                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { heightText = it },
                                label = { Text("Height (cm)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VibrantOrange,
                                    unfocusedBorderColor = SlateBorder,
                                    focusedTextColor = CrispWhite,
                                    unfocusedTextColor = CrispWhite,
                                    focusedLabelColor = VibrantOrange,
                                    unfocusedLabelColor = TextLightMuted
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("setting_height_input")
                            )

                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it },
                                label = { Text("Weight (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = VibrantOrange,
                                    unfocusedBorderColor = SlateBorder,
                                    focusedTextColor = CrispWhite,
                                    unfocusedTextColor = CrispWhite,
                                    focusedLabelColor = VibrantOrange,
                                    unfocusedLabelColor = TextLightMuted
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("setting_weight_input")
                            )
                        }

                        // Primary Fitness Goal Selection
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Primary Fitness Goal",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = TextLightSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                goalOptions.forEach { goalOption ->
                                    val isSelected = selectedGoal.equals(goalOption, ignoreCase = true)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedGoal = goalOption },
                                        label = { Text(goalOption, style = MaterialTheme.typography.labelSmall) },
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
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 2: Gemini Model & API Settings Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gemini_settings_card"),
                    colors = CardDefaults.cardColors(containerColor = SlateDarkCard),
                    shape = RoundedCornerShape(24.dp),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.linearGradient(listOf(VibrantOrange.copy(alpha = 0.5f), SlateBorder))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Gemini AI Engine & API Key",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = CrispWhite
                            )
                        }

                        // Model Selector
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Select Preferred Gemini Model",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = TextLightSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                modelOptions.forEach { modelName ->
                                    val isSelected = selectedModel.equals(modelName, ignoreCase = true)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedModel = modelName },
                                        label = {
                                            Text(
                                                text = modelName,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Psychology,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = if (isSelected) CrispWhite else RoyalBlue
                                            )
                                        },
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
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("model_chip_$modelName")
                                    )
                                }
                            }
                        }

                        // Custom Gemini API Key Field
                        OutlinedTextField(
                            value = customApiKey,
                            onValueChange = { customApiKey = it },
                            label = { Text("Custom Gemini API Key (Optional)") },
                            placeholder = { Text("AI Studio default key is active") },
                            leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = VibrantOrange) },
                            trailingIcon = {
                                IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                                    Icon(
                                        imageVector = if (apiKeyVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Key Visibility",
                                        tint = TextLightMuted
                                    )
                                }
                            },
                            visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoyalBlue,
                                unfocusedBorderColor = SlateBorder,
                                focusedTextColor = CrispWhite,
                                unfocusedTextColor = CrispWhite,
                                focusedLabelColor = RoyalBlue,
                                unfocusedLabelColor = TextLightMuted
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_api_key_input")
                        )

                        Surface(
                            color = DarkBackground,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (customApiKey.isBlank()) "Currently using AI Studio System API Key." else "Custom Gemini API key active.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextLightSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Save Action Button Card
            item {
                Button(
                    onClick = {
                        saveChanges()
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange, contentColor = CrispWhite),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_settings_full_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Member Settings & Return", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
