package com.personalai.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chunk_local_cache")
data class ChunkLocalCacheEntity(
    @PrimaryKey
    val id: String,
    val sessionId: String,
    val audioPath: String,
    val startTime: Int,
    val endTime: Int,
    val createdAt: Long
)