package com.trainingtracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.trainingtracker.data.dao.BodyPartDao
import com.trainingtracker.data.dao.ExerciseDao
import com.trainingtracker.data.dao.WeightRecordDao
import com.trainingtracker.data.entity.BodyPartEntity
import com.trainingtracker.data.entity.ExerciseEntity
import com.trainingtracker.data.entity.WeightRecordEntity

@Database(
    entities = [
        BodyPartEntity::class,
        ExerciseEntity::class,
        WeightRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bodyPartDao(): BodyPartDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun weightRecordDao(): WeightRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "training_tracker.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
