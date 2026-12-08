package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        AcademicSessionEntity::class,
        BoardEntity::class,
        TextbookEntity::class,
        ChapterEntity::class,
        ExerciseEntity::class,
        QuestionEntity::class,
        PracticeAttemptEntity::class,
        TestResultEntity::class,
        BadgeEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MathsMasterDatabase : RoomDatabase() {
    abstract fun dao(): MathsMasterDao

    companion object {
        @Volatile
        private var INSTANCE: MathsMasterDatabase? = null

        fun getInstance(context: Context): MathsMasterDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MathsMasterDatabase::class.java,
                    "maths_master.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
