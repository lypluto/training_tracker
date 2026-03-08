package com.trainingtracker.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = BodyPartEntity::class,
            parentColumns = ["id"],
            childColumns = ["bodyPartId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bodyPartId")]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bodyPartId: Long,
    val name: String,
    val nameZh: String? = null,
    val sortOrder: Int,
    /** "weight" | "time" | "count". For records: weight=kg/lb, time=minutes in weightKg, count=value in weightKg */
    val measurementType: String = "weight"
)
