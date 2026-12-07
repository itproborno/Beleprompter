package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ScriptEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BeleprompterDatabase : RoomDatabase() {
    abstract fun scriptDao(): ScriptDao

    companion object {
        @Volatile
        private var INSTANCE: BeleprompterDatabase? = null

        fun getInstance(context: Context): BeleprompterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BeleprompterDatabase::class.java,
                    "beleprompter.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
