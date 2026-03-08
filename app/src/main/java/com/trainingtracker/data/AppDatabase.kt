package com.trainingtracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bodyPartDao(): BodyPartDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun weightRecordDao(): WeightRecordDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN measurementType TEXT NOT NULL DEFAULT 'weight'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE body_parts SET name = 'Lower Body', nameZh = '下肢训练' WHERE name = 'Legs'")
                db.execSQL("INSERT INTO body_parts (name, nameZh, sortOrder) VALUES ('Cardio', '有氧运动', 8)")
                db.execSQL("UPDATE exercises SET measurementType = 'count' WHERE name = 'Pull-up'")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Single-Arm Dumbbell Row', '单边哑铃划船', 4, 'weight' FROM body_parts WHERE name = 'Back' LIMIT 1")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Biceps Curl', '二头弯举', 1, 'weight' FROM body_parts WHERE name = 'Arms' LIMIT 1")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Squat', '深蹲', 1, 'weight' FROM body_parts WHERE name = 'Lower Body' LIMIT 1")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Deadlift', '硬拉', 2, 'weight' FROM body_parts WHERE name = 'Lower Body' LIMIT 1")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Ab Wheel', '腹肌轮', 1, 'count' FROM body_parts WHERE name = 'Abs' LIMIT 1")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Hanging Leg Raise', '悬垂举腿', 2, 'count' FROM body_parts WHERE name = 'Abs' LIMIT 1")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Treadmill Incline Walking', '爬坡训练', 1, 'time' FROM body_parts WHERE name = 'Cardio' LIMIT 1")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Walking', '散步', 2, 'time' FROM body_parts WHERE name = 'Cardio' LIMIT 1")
                db.execSQL("INSERT INTO exercises (bodyPartId, name, nameZh, sortOrder, measurementType) SELECT id, 'Jogging', '慢跑', 3, 'time' FROM body_parts WHERE name = 'Cardio' LIMIT 1")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "training_tracker.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
        }
    }
}
