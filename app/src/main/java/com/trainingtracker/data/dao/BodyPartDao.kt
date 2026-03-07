package com.trainingtracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.trainingtracker.data.entity.BodyPartEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BodyPartDao {
    @Query("SELECT * FROM body_parts ORDER BY sortOrder ASC, id ASC")
    fun getAllFlow(): Flow<List<BodyPartEntity>>

    @Query("SELECT * FROM body_parts ORDER BY sortOrder ASC, id ASC")
    suspend fun getAll(): List<BodyPartEntity>

    @Query("SELECT * FROM body_parts WHERE id = :id")
    suspend fun getById(id: Long): BodyPartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(parts: List<BodyPartEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(part: BodyPartEntity): Long

    @Query("SELECT COALESCE(MAX(sortOrder), 0) + 1 FROM body_parts")
    suspend fun nextSortOrder(): Int

    @Delete
    suspend fun delete(part: BodyPartEntity)
}
