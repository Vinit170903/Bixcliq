package com.example

import android.app.Application
import com.example.data.ClassroomDatabase
import com.example.data.ClassroomRepository

class SmartClassroomApplication : Application() {
    val database: ClassroomDatabase by lazy { ClassroomDatabase.getDatabase(this) }
    val repository: ClassroomRepository by lazy { ClassroomRepository(database) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: SmartClassroomApplication
            private set
    }
}
