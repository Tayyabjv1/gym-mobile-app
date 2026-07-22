package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equipment")
data class EquipmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val targetMuscles: String,
    val photoUri: String? = null,
    val exercises: String,
    val instructions: String = "",
    val goalAlignment: String = "",
    val safetyTips: String = "",
    val apiUsed: String = "Google Gemini 3.5 Flash AI Vision",
    val addedAt: Long = System.currentTimeMillis()
)

