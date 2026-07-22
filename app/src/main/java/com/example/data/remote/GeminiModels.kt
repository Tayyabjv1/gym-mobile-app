package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null,
    @Json(name = "inline_data") val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    @Json(name = "mime_type") val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "response_mime_type") val responseMimeType: String? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

// --- Domain Models Parsed from Gemini JSON Outputs ---

@JsonClass(generateAdapter = true)
data class EquipmentScanResult(
    val equipmentName: String,
    val category: String,
    val targetMuscles: String,
    val exerciseSuggestions: List<String>,
    val instructions: String = "",
    val goalAlignment: String = "",
    val safetyTips: String = "",
    val apiUsed: String = "Google Gemini 3.5 Flash AI Vision"
)

@JsonClass(generateAdapter = true)
data class GeneratedExercise(
    val name: String,
    val equipmentName: String,
    val sets: Int,
    val reps: String,
    val targetMuscle: String,
    val instructions: String
)

@JsonClass(generateAdapter = true)
data class GeneratedWorkoutDay(
    val dayOfWeekNumber: Int,
    val dayName: String,
    val focusArea: String,
    val exercises: List<GeneratedExercise>
)

@JsonClass(generateAdapter = true)
data class GeneratedMeal(
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val title: String,
    val description: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int
)

@JsonClass(generateAdapter = true)
data class GeneratedDietDay(
    val dayOfWeekNumber: Int,
    val meals: List<GeneratedMeal>
)

@JsonClass(generateAdapter = true)
data class WeeklyPlanResult(
    val title: String,
    val targetCalories: Int,
    val targetProteinG: Int,
    val targetCarbsG: Int,
    val targetFatsG: Int,
    val nutritionAdvice: String,
    val workoutDays: List<GeneratedWorkoutDay>,
    val dietDays: List<GeneratedDietDay>
)

@JsonClass(generateAdapter = true)
data class MealAnalysisResult(
    val estimatedCalories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int,
    val habitScore: Int,
    val feedback: String
)
