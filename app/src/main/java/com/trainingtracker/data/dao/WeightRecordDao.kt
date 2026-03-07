package com.trainingtracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.trainingtracker.data.entity.WeightRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeightRecordDao {
    @Query("SELECT * FROM weight_records WHERE exerciseId = :exerciseId ORDER BY date ASC")
    fun getByExerciseFlow(exerciseId: Long): Flow<List<WeightRecordEntity>>

    @Query("SELECT * FROM weight_records WHERE exerciseId = :exerciseId ORDER BY date ASC")
    suspend fun getByExercise(exerciseId: Long): List<WeightRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: WeightRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<WeightRecordEntity>)

    @Update
    suspend fun update(record: WeightRecordEntity)

    @Delete
    suspend fun delete(record: WeightRecordEntity)
}
