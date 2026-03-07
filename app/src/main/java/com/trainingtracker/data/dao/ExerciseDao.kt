package com.trainingtracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trainingtracker.data.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises WHERE bodyPartId = :bodyPartId ORDER BY sortOrder ASC, id ASC")
    fun getByBodyPartFlow(bodyPartId: Long): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE bodyPartId = :bodyPartId ORDER BY sortOrder ASC, id ASC")
    suspend fun getByBodyPart(bodyPartId: Long): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getById(id: Long): ExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(exercise: ExerciseEntity): Long

    @Query("SELECT COALESCE(MAX(sortOrder), 0) + 1 FROM exercises WHERE bodyPartId = :bodyPartId")
    suspend fun nextSortOrder(bodyPartId: Long): Int

    @Delete
    suspend fun delete(exercise: ExerciseEntity)
}
