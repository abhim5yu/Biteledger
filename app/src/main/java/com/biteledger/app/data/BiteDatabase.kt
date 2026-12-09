package com.biteledger.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [FriendEntity::class, EntryEntity::class], version = 1, exportSchema = false)
abstract class BiteDatabase : RoomDatabase() {
    abstract fun dao(): BiteDao

    companion object {
        @Volatile private var instance: BiteDatabase? = null

        fun get(context: Context): BiteDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BiteDatabase::class.java,
                    "biteledger.db"
                ).build().also { instance = it }
            }
    }
}
