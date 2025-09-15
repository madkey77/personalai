package com.personalai.data.local

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.personalai.data.local.dao.*
import com.personalai.data.local.model.*

@Database(
    entities = [
        UserEntity::class,
        SessionEntity::class,
        TranscriptionEntity::class,
        HighlightEntity::class,
        ActionEntity::class,
        SyncJobEntity::class,
        ChunkLocalCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PersonalAIDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun sessionDao(): SessionDao
    abstract fun transcriptionDao(): TranscriptionDao
    abstract fun highlightDao(): HighlightDao
    abstract fun actionDao(): ActionDao
    abstract fun syncJobDao(): SyncJobDao
    abstract fun chunkLocalCacheDao(): ChunkLocalCacheDao

    companion object {
        @Volatile
        private var INSTANCE: PersonalAIDatabase? = null

        fun getDatabase(context: Context): PersonalAIDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PersonalAIDatabase::class.java,
                    "personal_ai_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}