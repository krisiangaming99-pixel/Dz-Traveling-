package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SavedRouteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MasarDatabase : RoomDatabase() {
    abstract fun savedRouteDao(): SavedRouteDao

    companion object {
        @Volatile
        private var INSTANCE: MasarDatabase? = null

        fun getInstance(context: Context): MasarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MasarDatabase::class.java,
                    "masar_guelma_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
