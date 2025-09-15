package com.personalai.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_jobs")
data class SyncJobEntity(
    @PrimaryKey
    val id: String,
    val entity: String, // e.g., "Session", "Transcription"
    val entityId: String,
    val status: String, // e.g., "pending", "in_progress", "success", "failure"
    val createdAt: Long,
    val updatedAt: Long
)