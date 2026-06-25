package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Task::class, Course::class, AcademicClass::class, Question::class, Reflection::class, MentorSession::class], version = 8, exportSchema = false)
abstract class AimosDatabase : RoomDatabase() {
    abstract fun aimosDao(): AimosDao
    
    companion object {
        @Volatile
        private var INSTANCE: AimosDatabase? = null

        fun getDatabase(context: Context): AimosDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AimosDatabase::class.java,
                    "aimos_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
