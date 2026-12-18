package com.example.mobile_apps_s00273433.data

import android.content.Context
import androidx.room.*

//Room database
@Database(entities = [Project::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao
    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        //builder for databse
        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "diy_log.db",
                ).build().also { instance = it }
            }
    }
}