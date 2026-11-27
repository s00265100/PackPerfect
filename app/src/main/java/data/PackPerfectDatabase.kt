package com.example.packperfect.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Trip::class],
    version = 1,
    exportSchema = false
)
abstract class PackPerfectDatabase : RoomDatabase() {

    abstract fun tripDao(): TripDao

    companion object {

        // single database instance
        @Volatile
        private var INSTANCE: PackPerfectDatabase? = null

        fun getDatabase(context: Context): PackPerfectDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PackPerfectDatabase::class.java,
                    "packperfect_database"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }
}