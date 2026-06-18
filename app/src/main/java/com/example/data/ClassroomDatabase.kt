package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Student::class,
        Quiz::class,
        Question::class,
        QuizHistory::class,
        ScanResult::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ClassroomDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao
    abstract fun quizDao(): QuizDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: ClassroomDatabase? = null

        fun getDatabase(context: Context): ClassroomDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClassroomDatabase::class.java,
                    "classroom_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
