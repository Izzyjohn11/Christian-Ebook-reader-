package com.example.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.database.entities.ReadingPlanEntity
import com.example.data.database.entities.ReadingPlanProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingPlanDao {
    @Query("SELECT * FROM reading_plans")
    fun getAllReadingPlans(): Flow<List<ReadingPlanEntity>>

    @Query("SELECT * FROM reading_plans WHERE id = :id")
    suspend fun getPlanById(id: String): ReadingPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<ReadingPlanEntity>)

    @Query("SELECT * FROM reading_plan_progress WHERE planId = :planId")
    fun getProgressForPlan(planId: String): Flow<List<ReadingPlanProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: ReadingPlanProgressEntity)

    @Query("UPDATE reading_plan_progress SET isCompleted = :completed, completedTimestamp = :timestamp WHERE id = :id")
    suspend fun updateDayProgress(id: String, completed: Boolean, timestamp: Long)

    @Query("SELECT COUNT(*) FROM reading_plan_progress WHERE isCompleted = 1")
    fun getTotalDaysCompleted(): Flow<Int>

    @Query("DELETE FROM reading_plans WHERE id IN ('plan_foundations', 'plan_psalms_proverbs')")
    suspend fun deleteSamplePlans()
}
