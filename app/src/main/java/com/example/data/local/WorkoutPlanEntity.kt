package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_plans")
data class WorkoutPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val goal: String,
    val fitnessLevel: String,
    val daysPerWeek: Int,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_days")
data class WorkoutDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val dayName: String,
    val dayOfWeekNumber: Int,
    val focusArea: String
)

@Entity(tableName = "exercise_items")
data class ExerciseItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutDayId: Long,
    val exerciseName: String,
    val equipmentName: String,
    val sets: Int,
    val reps: String,
    val targetMuscle: String,
    val instructions: String,
    val isCompleted: Boolean = false
)
