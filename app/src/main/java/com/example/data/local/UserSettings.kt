package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserProfile(
    val name: String = "Gym Member",
    val age: Int = 26,
    val heightCm: Double = 175.0,
    val weightKg: Double = 72.0,
    val goal: String = "Muscle Building & Strength",
    val customApiKey: String = "",
    val selectedModel: String = "gemini-2.5-flash"
) {
    val effectiveApiKey: String
        get() = customApiKey.ifBlank { BuildConfig.GEMINI_API_KEY }

    val effectiveModel: String
        get() = selectedModel.ifBlank { "gemini-2.5-flash" }
}

class UserSettingsRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_gym_settings", Context.MODE_PRIVATE)

    private val _userProfile = MutableStateFlow(loadProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private fun loadProfile(): UserProfile {
        return UserProfile(
            name = prefs.getString("user_name", "Gym Member") ?: "Gym Member",
            age = prefs.getInt("user_age", 26),
            heightCm = prefs.getFloat("user_height", 175.0f).toDouble(),
            weightKg = prefs.getFloat("user_weight", 72.0f).toDouble(),
            goal = prefs.getString("user_goal", "Muscle Building & Strength") ?: "Muscle Building & Strength",
            customApiKey = prefs.getString("custom_api_key", "") ?: "",
            selectedModel = prefs.getString("selected_model", "gemini-2.5-flash") ?: "gemini-2.5-flash"
        )
    }

    fun saveProfile(profile: UserProfile) {
        prefs.edit().apply {
            putString("user_name", profile.name)
            putInt("user_age", profile.age)
            putFloat("user_height", profile.heightCm.toFloat())
            putFloat("user_weight", profile.weightKg.toFloat())
            putString("user_goal", profile.goal)
            putString("custom_api_key", profile.customApiKey)
            putString("selected_model", profile.selectedModel)
            apply()
        }
        _userProfile.value = profile
    }
}
