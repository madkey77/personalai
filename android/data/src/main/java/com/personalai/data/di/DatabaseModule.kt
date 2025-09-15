package com.personalai.data.di

import android.content.Context
import com.personalai.data.local.PersonalAIDatabase
import com.personalai.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PersonalAIDatabase {
        return PersonalAIDatabase.getDatabase(context)
    }

    @Provides
    fun provideUserDao(database: PersonalAIDatabase): UserDao = database.userDao()

    @Provides
    fun provideSessionDao(database: PersonalAIDatabase): SessionDao = database.sessionDao()

    @Provides
    fun provideTranscriptionDao(database: PersonalAIDatabase): TranscriptionDao = database.transcriptionDao()

    @Provides
    fun provideHighlightDao(database: PersonalAIDatabase): HighlightDao = database.highlightDao()

    @Provides
    fun provideActionDao(database: PersonalAIDatabase): ActionDao = database.actionDao()

    @Provides
    fun provideSyncJobDao(database: PersonalAIDatabase): SyncJobDao = database.syncJobDao()

    @Provides
    fun provideChunkLocalCacheDao(database: PersonalAIDatabase): ChunkLocalCacheDao = database.chunkLocalCacheDao()
}