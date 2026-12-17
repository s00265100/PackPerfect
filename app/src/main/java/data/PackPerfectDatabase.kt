package com.example.packperfect.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Trip::class, PackingItem::class],
    version = 3,
    exportSchema = false
)
abstract class PackPerfectDatabase : RoomDatabase() {

    abstract fun tripDao(): TripDao
    abstract fun packingItemDao(): PackingItemDao

    companion object {

        // upgrades database without losing saved trips
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS packing_items (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        tripId INTEGER NOT NULL,
                        itemName TEXT NOT NULL,
                        quantity INTEGER NOT NULL,
                        category TEXT NOT NULL,
                        isPacked INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // adds photo path to packing items
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE packing_items ADD COLUMN photoPath TEXT"
                )
            }
        }

        // single database instance
        @Volatile
        private var INSTANCE: PackPerfectDatabase? = null

        fun getDatabase(context: Context): PackPerfectDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PackPerfectDatabase::class.java,
                    "packperfect_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()

                INSTANCE = instance

                instance
            }
        }
    }
}