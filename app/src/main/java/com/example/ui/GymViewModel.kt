package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.remote.EquipmentScanResult
import com.example.data.repository.GymRepository
import com.example.data.repository.toBase64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class GymViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = GymRepository(db)
    private val userSettingsRepo = UserSettingsRepository(application)

    val userProfile = userSettingsRepo.userProfile

    fun saveUserProfile(profile: UserProfile) {
        userSettingsRepo.saveProfile(profile)
        _statusMessage.value = "Settings saved for ${profile.name}!"
    }

    // UI States
    val equipmentList = repository.equipmentList.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val activePlan = repository.activeWorkoutPlan.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val weightLogs = repository.weightLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val latestWeight = repository.latestWeightLog.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val mealLogs = repository.mealLogs.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDayId = MutableStateFlow<Long?>(null)
    val selectedDayId = _selectedDayId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val workoutDays: StateFlow<List<WorkoutDayEntity>> = activePlan.flatMapLatest { plan ->
        if (plan != null) repository.getWorkoutDays(plan.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val exercisesForDay: StateFlow<List<ExerciseItemEntity>> = _selectedDayId.flatMapLatest { dayId ->
        if (dayId != null) repository.getExercisesForDay(dayId) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val dietPlan: StateFlow<DietPlanEntity?> = activePlan.flatMapLatest { plan ->
        if (plan != null) repository.getDietPlan(plan.id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val mealPlanItems: StateFlow<List<MealPlanItemEntity>> = dietPlan.flatMapLatest { diet ->
        if (diet != null) repository.getMealPlanItems(diet.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Processing Flags
    private val _isGeneratingPlan = MutableStateFlow(false)
    val isGeneratingPlan = _isGeneratingPlan.asStateFlow()

    private val _isScanningEquipment = MutableStateFlow(false)
    val isScanningEquipment = _isScanningEquipment.asStateFlow()

    private val _isAnalyzingMeal = MutableStateFlow(false)
    val isAnalyzingMeal = _isAnalyzingMeal.asStateFlow()

    private val _scanResult = MutableStateFlow<EquipmentScanResult?>(null)
    val scanResult = _scanResult.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage = _statusMessage.asStateFlow()

    init {
        // Automatically select first workout day when workout days change
        viewModelScope.launch {
            workoutDays.collect { days ->
                if (days.isNotEmpty() && (_selectedDayId.value == null || days.none { it.id == _selectedDayId.value })) {
                    _selectedDayId.value = days.first().id
                }
            }
        }

        // Start clean with Room local database persistence
    }

    fun selectWorkoutDay(dayId: Long) {
        _selectedDayId.value = dayId
    }

    fun toggleExerciseCompleted(exerciseId: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleExerciseCompleted(exerciseId, !currentStatus)
        }
    }

    fun toggleMealCompleted(mealId: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleMealCompleted(mealId, !currentStatus)
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun scanEquipmentFromBitmap(bitmap: Bitmap, context: Context) {
        viewModelScope.launch {
            _isScanningEquipment.value = true
            try {
                // Save bitmap to persistent internal storage file
                val savedImagePath = withContext(Dispatchers.IO) {
                    val imagesDir = File(context.filesDir, "machine_images")
                    if (!imagesDir.exists()) imagesDir.mkdirs()
                    val imageFile = File(imagesDir, "machine_${System.currentTimeMillis()}.jpg")
                    val fos = FileOutputStream(imageFile)
                    try {
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                    } finally {
                        fos.close()
                    }
                    imageFile.absolutePath
                }

                val base64 = bitmap.toBase64()
                val profile = userProfile.value
                val result = repository.scanEquipmentImage(base64, profile)
                _scanResult.value = result

                if (result.category != "Invalid Image") {
                    // Save to Room DB with local image file path & full AI breakdown
                    repository.addEquipment(
                        EquipmentEntity(
                            name = result.equipmentName,
                            category = result.category,
                            targetMuscles = result.targetMuscles,
                            photoUri = savedImagePath,
                            exercises = result.exerciseSuggestions.joinToString(", "),
                            instructions = result.instructions,
                            goalAlignment = result.goalAlignment,
                            safetyTips = result.safetyTips,
                            apiUsed = result.apiUsed
                        )
                    )
                    _statusMessage.value = "Identified & Saved: ${result.equipmentName}"
                } else {
                    _statusMessage.value = "Image not recognized as gym equipment."
                }
            } catch (e: Exception) {
                _statusMessage.value = "Failed to process machine photo. Please check your API key."
            } finally {
                _isScanningEquipment.value = false
            }
        }
    }

    fun addManualEquipment(name: String, category: String, targetMuscles: String) {
        viewModelScope.launch {
            repository.addEquipment(
                EquipmentEntity(
                    name = name,
                    category = category,
                    targetMuscles = targetMuscles,
                    exercises = "Standard machine sets, Controlled eccentric reps",
                    instructions = "1. Adjust machine position to fit your body height comfortably.\n2. Select appropriate working weight resistance.\n3. Perform repetitions through full active range of motion.",
                    goalAlignment = "Provides target progressive overload to support your muscle building & strength objectives.",
                    safetyTips = "Keep core engaged and maintain stable back posture throughout the exercise.",
                    apiUsed = "Manual Registry"
                )
            )
            _statusMessage.value = "Added equipment: $name"
        }
    }

    fun removeEquipment(id: Long) {
        viewModelScope.launch {
            repository.deleteEquipment(id)
            _statusMessage.value = "Equipment removed"
        }
    }

    fun generateWeeklyPlan(
        goal: String? = null,
        fitnessLevel: String = "Intermediate",
        daysPerWeek: Int = 4,
        dietPreference: String = "Balanced High Protein"
    ) {
        viewModelScope.launch {
            _isGeneratingPlan.value = true
            val equipmentNames = equipmentList.value.map { it.name }
            val profile = userProfile.value

            val success = repository.generateWeeklyPlan(
                equipmentNames = equipmentNames,
                userProfile = if (goal != null) profile.copy(goal = goal) else profile,
                fitnessLevel = fitnessLevel,
                daysPerWeek = daysPerWeek,
                dietPreference = dietPreference
            )

            if (success) {
                _statusMessage.value = "Generated AI plan for ${profile.name} using ${profile.effectiveModel}!"
            } else {
                _statusMessage.value = "Error creating plan. Please check internet connection."
            }
            _isGeneratingPlan.value = false
        }
    }

    fun logWeight(weightKg: Double, note: String? = null) {
        viewModelScope.launch {
            repository.logWeight(weightKg, System.currentTimeMillis(), note)
            _statusMessage.value = "Logged weight: $weightKg kg"
        }
    }

    fun deleteWeightLog(id: Long) {
        viewModelScope.launch {
            repository.deleteWeightLog(id)
        }
    }

    fun logMeal(foodDescription: String, mealType: String, bitmap: Bitmap? = null) {
        viewModelScope.launch {
            _isAnalyzingMeal.value = true
            try {
                val base64 = bitmap?.toBase64()
                val log = repository.analyzeEatingHabit(foodDescription, base64, mealType)
                _statusMessage.value = "Logged meal: ${log.calories} kcal estimated"
            } catch (e: Exception) {
                _statusMessage.value = "Logged meal"
            } finally {
                _isAnalyzingMeal.value = false
            }
        }
    }

    fun deleteMealLog(id: Long) {
        viewModelScope.launch {
            repository.deleteMealLog(id)
        }
    }
}
