package com.biteledger.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [FriendEntity::class, EntryEntity::class], version = 2, exportSchema = false)
abstract class BiteDatabase : RoomDatabase() {
    abstract fun dao(): BiteDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE friends ADD COLUMN secondaryName TEXT")
                db.execSQL("ALTER TABLE friends ADD COLUMN lastDailyActionAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE friends ADD COLUMN lastDailyActionAdded INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile private var instance: BiteDatabase? = null

        fun get(context: Context): BiteDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BiteDatabase::class.java,
                    "biteledger.db"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
