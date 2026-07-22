package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipmentDao {
    @Query("SELECT * FROM equipment ORDER BY addedAt DESC")
    fun getAllEquipment(): Flow<List<EquipmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEquipment(equipment: EquipmentEntity): Long

    @Query("DELETE FROM equipment WHERE id = :id")
    suspend fun deleteEquipment(id: Long)

    @Query("SELECT COUNT(*) FROM equipment")
    suspend fun getEquipmentCount(): Int
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_plans WHERE isActive = 1 LIMIT 1")
    fun getActiveWorkoutPlan(): Flow<WorkoutPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutPlan(plan: WorkoutPlanEntity): Long

    @Query("UPDATE workout_plans SET isActive = 0")
    suspend fun deactivateAllPlans()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutDays(days: List<WorkoutDayEntity>): List<Long>

    @Query("SELECT * FROM workout_days WHERE planId = :planId ORDER BY dayOfWeekNumber ASC")
    fun getWorkoutDaysForPlan(planId: Long): Flow<List<WorkoutDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseItems(items: List<ExerciseItemEntity>)

    @Query("SELECT * FROM exercise_items WHERE workoutDayId = :workoutDayId")
    fun getExercisesForDay(workoutDayId: Long): Flow<List<ExerciseItemEntity>>

    @Query("UPDATE exercise_items SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateExerciseCompletion(id: Long, isCompleted: Boolean)
}

@Dao
interface DietDao {
    @Query("SELECT * FROM diet_plans WHERE planId = :planId LIMIT 1")
    fun getDietPlanForWorkout(planId: Long): Flow<DietPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDietPlan(dietPlan: DietPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlanItems(items: List<MealPlanItemEntity>)

    @Query("SELECT * FROM meal_plan_items WHERE dietPlanId = :dietPlanId ORDER BY dayOfWeekNumber ASC")
    fun getMealPlanItems(dietPlanId: Long): Flow<List<MealPlanItemEntity>>

    @Query("UPDATE meal_plan_items SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateMealCompletion(id: Long, isCompleted: Boolean)
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_logs ORDER BY dateMillis ASC")
    fun getAllWeightLogs(): Flow<List<WeightLogEntity>>

    @Query("SELECT * FROM weight_logs ORDER BY dateMillis DESC LIMIT 1")
    fun getLatestWeightLog(): Flow<WeightLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(weightLog: WeightLogEntity): Long

    @Query("DELETE FROM weight_logs WHERE id = :id")
    suspend fun deleteWeightLog(id: Long)
}

@Dao
interface MealLogDao {
    @Query("SELECT * FROM meal_logs ORDER BY dateMillis DESC")
    fun getAllMealLogs(): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs WHERE dateMillis >= :startOfDayMillis AND dateMillis < :endOfDayMillis ORDER BY dateMillis ASC")
    fun getMealLogsForDay(startOfDayMillis: Long, endOfDayMillis: Long): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealLog(mealLog: MealLogEntity): Long

    @Query("DELETE FROM meal_logs WHERE id = :id")
    suspend fun deleteMealLog(id: Long)
}
