package com.example.concert.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.TypeConverters
import com.example.concert.model.Concert
import com.example.concert.model.Converters

@Database(entities = [Concert::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun concertDao(): ConcertDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add the new nullable column 'timezoneId' to the concerts table.
                database.execSQL("ALTER TABLE concerts ADD COLUMN timezoneId TEXT")

                // Populate existing rows with the device default timezone id to avoid nulls.
                // Escape single quotes in the timezone id for SQL safety.
                val tz = java.util.TimeZone.getDefault().id.replace("'", "''")
                database.execSQL("UPDATE concerts SET timezoneId = '$tz' WHERE timezoneId IS NULL")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "concerts.db"
                ).addMigrations(MIGRATION_1_2).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
