package com.example.homedash.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.homedash.data.model.ServerConfig

@Database(entities = [ServerConfig::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class HomeDashDatabase : RoomDatabase() {
    abstract fun serverDao(): ServerDao

    companion object {
        @Volatile
        private var INSTANCE: HomeDashDatabase? = null

        fun getDatabase(context: Context): HomeDashDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HomeDashDatabase::class.java,
                    "homedash_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

