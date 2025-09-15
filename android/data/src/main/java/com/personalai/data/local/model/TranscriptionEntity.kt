package com.personalai.data.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "transcriptions",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TranscriptionEntity(
    @PrimaryKey
    val id: String,
    val sessionId: String,
    val text: String,
    val timestamps: String, // JSON string
    val speakerInfo: String, // JSON string
    val createdAt: Long,
    val updatedAt: Long
)