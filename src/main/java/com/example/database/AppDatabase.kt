package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ScanHistoryEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scanHistoryDao(): ScanHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scan_history ADD COLUMN verdict TEXT NOT NULL DEFAULT 'UNVERIFIED'")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN explanation TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN credibleSourcesJson TEXT NOT NULL DEFAULT '[]'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scan_history ADD COLUMN confidenceLevel TEXT NOT NULL DEFAULT 'MEDIUM'")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN confidenceNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN mainClaim TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN keyEntitiesJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN supportingEvidenceJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN contradictingEvidenceJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN webSearchQueriesJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN usedLiveWebSearch INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scan_history ADD COLUMN sourceType TEXT NOT NULL DEFAULT 'SCAN'")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN sourceUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE scan_history ADD COLUMN sourceDisplayName TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "is_it_chrue_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
