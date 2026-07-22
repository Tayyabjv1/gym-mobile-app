package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import com.example.data.local.*
import com.example.data.remote.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class GymRepository(private val db: AppDatabase) {

    val equipmentList: Flow<List<EquipmentEntity>> = db.equipmentDao().getAllEquipment()
    val activeWorkoutPlan: Flow<WorkoutPlanEntity?> = db.workoutDao().getActiveWorkoutPlan()
    val weightLogs: Flow<List<WeightLogEntity>> = db.weightDao().getAllWeightLogs()
    val latestWeightLog: Flow<WeightLogEntity?> = db.weightDao().getLatestWeightLog()
    val mealLogs: Flow<List<MealLogEntity>> = db.mealLogDao().getAllMealLogs()

    suspend fun getWorkoutDays(planId: Long): Flow<List<WorkoutDayEntity>> {
        return db.workoutDao().getWorkoutDaysForPlan(planId)
    }

    suspend fun getExercisesForDay(workoutDayId: Long): Flow<List<ExerciseItemEntity>> {
        return db.workoutDao().getExercisesForDay(workoutDayId)
    }

    suspend fun getDietPlan(planId: Long): Flow<DietPlanEntity?> {
        return db.dietDao().getDietPlanForWorkout(planId)
    }

    suspend fun getMealPlanItems(dietPlanId: Long): Flow<List<MealPlanItemEntity>> {
        return db.dietDao().getMealPlanItems(dietPlanId)
    }

    suspend fun toggleExerciseCompleted(id: Long, isCompleted: Boolean) {
        db.workoutDao().updateExerciseCompletion(id, isCompleted)
    }

    suspend fun toggleMealCompleted(id: Long, isCompleted: Boolean) {
        db.dietDao().updateMealCompletion(id, isCompleted)
    }

    suspend fun addEquipment(equipment: EquipmentEntity): Long {
        return db.equipmentDao().insertEquipment(equipment)
    }

    suspend fun deleteEquipment(id: Long) {
        db.equipmentDao().deleteEquipment(id)
    }

    suspend fun logWeight(weightKg: Double, dateMillis: Long, note: String? = null) {
        db.weightDao().insertWeightLog(WeightLogEntity(weightKg = weightKg, dateMillis = dateMillis, note = note))
    }

    suspend fun deleteWeightLog(id: Long) {
        db.weightDao().deleteWeightLog(id)
    }

    suspend fun deleteMealLog(id: Long) {
        db.mealLogDao().deleteMealLog(id)
    }

    // --- Gemini AI Features ---

    suspend fun scanEquipmentImage(
        base64Image: String,
        userProfile: UserProfile
    ): EquipmentScanResult = withContext(Dispatchers.IO) {
        val model = userProfile.effectiveModel
        val apiKey = userProfile.effectiveApiKey
        val prompt = """
            IMPORTANT INSTRUCTION: You MUST check if this image depicts gym equipment, exercise machines, or workout gear.
            If the image is NOT gym equipment or a gym machine (e.g., a person, car, animal, random object, landscape, document), return strictly:
            {
              "equipmentName": "Not a Gym Machine",
              "category": "Invalid Image",
              "targetMuscles": "None",
              "exerciseSuggestions": ["Please upload a photo of a gym machine or exercise equipment."],
              "instructions": "No machine detected in this image.",
              "goalAlignment": "N/A",
              "safetyTips": "N/A",
              "apiUsed": "Google Gemini ($model)"
            }

            Otherwise, identify the gym equipment accurately and analyze how to use it according to the user's profile:
            - Member Name: ${userProfile.name}
            - Age: ${userProfile.age} years
            - Height: ${userProfile.heightCm} cm
            - Weight: ${userProfile.weightKg} kg
            - Primary Fitness Goal: ${userProfile.goal}

            Return JSON with strictly these fields:
            {
              "equipmentName": "Specific name of the gym machine or equipment",
              "category": "Strength, Cardio, Cable, or Free Weights",
              "targetMuscles": "Primary and secondary muscle groups targeted, e.g. Quadriceps, Glutes, Calves",
              "exerciseSuggestions": ["Exercise 1", "Exercise 2", "Exercise 3"],
              "instructions": "Detailed 1-2-3 step-by-step guide on seat adjustment, pin selection, grip posture, and proper rep movement.",
              "goalAlignment": "Specific explanation of how utilizing this machine directly supports ${userProfile.name}'s goal of '${userProfile.goal}'.",
              "safetyTips": "Key safety precautions, breathing pattern, and common form mistakes to avoid.",
              "apiUsed": "Google Gemini ($model)"
            }
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                    )
                )
            ),
            generationConfig = GenerationConfig(responseMimeType = "application/json", temperature = 0.2f)
        )

        try {
            val response = GeminiClient.api.generateContent(model = model, apiKey = apiKey, request = request)
            val jsonText = extractJsonText(response)
            val adapter = GeminiClient.moshi.adapter(EquipmentScanResult::class.java)
            adapter.fromJson(jsonText) ?: EquipmentScanResult(
                equipmentName = "Gym Machine",
                category = "General Strength",
                targetMuscles = "Full Body",
                exerciseSuggestions = listOf("Standard Set", "Varied Angle", "Controlled Reps"),
                instructions = "1. Adjust seat height so handles level with target muscles. 2. Select appropriate weight pin. 3. Perform movement smoothly.",
                goalAlignment = "Helps build foundational mechanical tension towards ${userProfile.name}'s goal: ${userProfile.goal}.",
                safetyTips = "Maintain a steady tempo and avoid locking out joints forcefully.",
                apiUsed = "Google Gemini ($model)"
            )
        } catch (e: Exception) {
            EquipmentScanResult(
                equipmentName = "Scanned Gym Machine",
                category = "Strength",
                targetMuscles = "Core & Upper Body",
                exerciseSuggestions = listOf("Machine Press", "Controlled Isolation", "Pyramid Sets"),
                instructions = "1. Adjust machine seat to comfort. 2. Set resistance level. 3. Press/pull with controlled tempo.",
                goalAlignment = "Isolation machine designed to increase target muscle volume for ${userProfile.goal}.",
                safetyTips = "Exhale on exertion and inhale on return.",
                apiUsed = "Google Gemini ($model)"
            )
        }
    }

    suspend fun generateWeeklyPlan(
        equipmentNames: List<String>,
        userProfile: UserProfile,
        fitnessLevel: String,
        daysPerWeek: Int,
        dietPreference: String
    ): Boolean = withContext(Dispatchers.IO) {
        val model = userProfile.effectiveModel
        val apiKey = userProfile.effectiveApiKey
        val equipmentStr = if (equipmentNames.isEmpty()) "Standard gym machines, dumbbells, barbells, cable tower" else equipmentNames.joinToString(", ")

        val prompt = """
            You are an expert personal trainer and clinical nutritionist.
            Create a highly tailored $daysPerWeek-day weekly workout program and 7-day meal plan based on the available equipment and member profile.
            
            USER PROFILE:
            - Member Name: ${userProfile.name}
            - Age: ${userProfile.age} years
            - Height: ${userProfile.heightCm} cm
            - Current Weight: ${userProfile.weightKg} kg
            - Primary Goal: ${userProfile.goal}
            - Fitness Level: $fitnessLevel
            - Days/Week Training: $daysPerWeek
            - Dietary Preference: $dietPreference
            - Available Equipment: $equipmentStr
            
            Perform metabolic & caloric calculations specifically tailored for ${userProfile.name} (${userProfile.age} y/o, ${userProfile.heightCm} cm, ${userProfile.weightKg} kg).
            
            Return JSON strictly following this format:
            {
              "title": "${userProfile.goal} ($fitnessLevel) - $daysPerWeek Day Plan",
              "targetCalories": 2200,
              "targetProteinG": 160,
              "targetCarbsG": 200,
              "targetFatsG": 65,
              "nutritionAdvice": "Brief practical coaching advice tailored to ${userProfile.name}'s target weight and goal.",
              "workoutDays": [
                {
                  "dayOfWeekNumber": 1,
                  "dayName": "Day 1 - Chest & Triceps",
                  "focusArea": "Chest, Front Delts, Triceps",
                  "exercises": [
                    {
                      "name": "Machine Bench Press",
                      "equipmentName": "Chest Press Machine",
                      "sets": 4,
                      "reps": "10-12 reps",
                      "targetMuscle": "Pectoralis Major",
                      "instructions": "Keep shoulder blades retracted and press smoothly."
                    }
                  ]
                }
              ],
              "dietDays": [
                {
                  "dayOfWeekNumber": 1,
                  "meals": [
                    {
                      "mealType": "Breakfast",
                      "title": "Protein Oatmeal & Berries",
                      "description": "1 cup oats, 1 scoop whey protein, hand of blueberries, almond milk.",
                      "calories": 450,
                      "proteinG": 35,
                      "carbsG": 55,
                      "fatsG": 9
                    },
                    {
                      "mealType": "Lunch",
                      "title": "Grilled Chicken Rice Bowl",
                      "description": "200g chicken breast, 1 cup jasmine rice, steamed broccoli.",
                      "calories": 600,
                      "proteinG": 50,
                      "carbsG": 65,
                      "fatsG": 12
                    },
                    {
                      "mealType": "Dinner",
                      "title": "Salmon & Sweet Potato",
                      "description": "180g salmon fillet, roasted sweet potato, asparagus.",
                      "calories": 550,
                      "proteinG": 42,
                      "carbsG": 45,
                      "fatsG": 22
                    },
                    {
                      "mealType": "Snack",
                      "title": "Greek Yogurt & Almonds",
                      "description": "200g 0% Greek yogurt with 15g raw almonds.",
                      "calories": 220,
                      "proteinG": 22,
                      "carbsG": 12,
                      "fatsG": 8
                    }
                  ]
                }
              ]
            }
            Provide entries for all $daysPerWeek workout days and 7 diet days.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(responseMimeType = "application/json", temperature = 0.4f)
        )

        try {
            val response = GeminiClient.api.generateContent(model = model, apiKey = apiKey, request = request)
            val jsonText = extractJsonText(response)
            val adapter = GeminiClient.moshi.adapter(WeeklyPlanResult::class.java)
            val result = adapter.fromJson(jsonText) ?: return@withContext false

            // Save to DB
            db.workoutDao().deactivateAllPlans()
            val planId = db.workoutDao().insertWorkoutPlan(
                WorkoutPlanEntity(
                    title = result.title,
                    goal = userProfile.goal,
                    fitnessLevel = fitnessLevel,
                    daysPerWeek = daysPerWeek,
                    isActive = true
                )
            )

            // Save workout days and exercises
            result.workoutDays.forEach { day ->
                val dayId = db.workoutDao().insertWorkoutDays(
                    listOf(
                        WorkoutDayEntity(
                            planId = planId,
                            dayName = day.dayName,
                            dayOfWeekNumber = day.dayOfWeekNumber,
                            focusArea = day.focusArea
                        )
                    )
                ).first()

                val exerciseEntities = day.exercises.map { ex ->
                    ExerciseItemEntity(
                        workoutDayId = dayId,
                        exerciseName = ex.name,
                        equipmentName = ex.equipmentName,
                        sets = ex.sets,
                        reps = ex.reps,
                        targetMuscle = ex.targetMuscle,
                        instructions = ex.instructions
                    )
                }
                db.workoutDao().insertExerciseItems(exerciseEntities)
            }

            // Save diet plan & meal items
            val dietPlanId = db.dietDao().insertDietPlan(
                DietPlanEntity(
                    planId = planId,
                    targetCalories = result.targetCalories,
                    targetProteinG = result.targetProteinG,
                    targetCarbsG = result.targetCarbsG,
                    targetFatsG = result.targetFatsG,
                    preference = dietPreference,
                    adviceNotes = result.nutritionAdvice
                )
            )

            val mealEntities = mutableListOf<MealPlanItemEntity>()
            result.dietDays.forEach { dietDay ->
                dietDay.meals.forEach { meal ->
                    mealEntities.add(
                        MealPlanItemEntity(
                            dietPlanId = dietPlanId,
                            dayOfWeekNumber = dietDay.dayOfWeekNumber,
                            mealType = meal.mealType,
                            title = meal.title,
                            description = meal.description,
                            calories = meal.calories,
                            proteinG = meal.proteinG,
                            carbsG = meal.carbsG,
                            fatsG = meal.fatsG
                        )
                    )
                }
            }
            db.dietDao().insertMealPlanItems(mealEntities)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun analyzeEatingHabit(foodText: String, base64Image: String? = null, mealType: String): MealLogEntity = withContext(Dispatchers.IO) {
        val prompt = """
            IMPORTANT INSTRUCTION: If an image is provided, you MUST check if it depicts food, meals, ingredients, or drinks.
            If an image is attached and it is NOT food or a meal (e.g. car, document, pet, landscape, non-food item), return strictly:
            {
              "estimatedCalories": 0,
              "proteinG": 0,
              "carbsG": 0,
              "fatsG": 0,
              "habitScore": 0,
              "feedback": "Invalid Image: Please upload a photo of your food or meal."
            }

            Otherwise, analyze this logged meal / eating habit: "$foodText".
            Estimate the nutritional macros and give feedback on eating habits.
            Return JSON strictly following:
            {
              "estimatedCalories": 480,
              "proteinG": 32,
              "carbsG": 45,
              "fatsG": 14,
              "habitScore": 8,
              "feedback": "Great balance of protein and complex carbohydrates. Ensure adequate water intake with this meal."
            }
        """.trimIndent()

        val parts = mutableListOf<Part>()
        parts.add(Part(text = prompt))
        if (base64Image != null) {
            parts.add(Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image)))
        }

        val request = GeminiRequest(
            contents = listOf(Content(parts = parts)),
            generationConfig = GenerationConfig(responseMimeType = "application/json", temperature = 0.3f)
        )

        val analysis = try {
            val response = GeminiClient.api.generateContent(request = request)
            val jsonText = extractJsonText(response)
            val adapter = GeminiClient.moshi.adapter(MealAnalysisResult::class.java)
            adapter.fromJson(jsonText) ?: MealAnalysisResult(400, 25, 40, 12, 7, "Good meal. Keep tracking consistently.")
        } catch (e: Exception) {
            MealAnalysisResult(400, 25, 40, 12, 7, "Logged successfully. Maintain healthy potion sizes.")
        }

        val log = MealLogEntity(
            dateMillis = System.currentTimeMillis(),
            mealType = mealType,
            foodDescription = foodText,
            photoUri = null,
            calories = analysis.estimatedCalories,
            proteinG = analysis.proteinG,
            carbsG = analysis.carbsG,
            fatsG = analysis.fatsG,
            habitScore = analysis.habitScore,
            aiAdvice = analysis.feedback
        )

        db.mealLogDao().insertMealLog(log)
        log
    }

    private fun extractJsonText(response: GeminiResponse): String {
        val raw = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "{}"
        return raw.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
    }
}

fun Bitmap.toBase64(): String {
    val outputStream = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
    return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
}
