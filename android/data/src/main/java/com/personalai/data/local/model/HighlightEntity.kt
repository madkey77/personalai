package com.personalai.data.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "highlights",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class HighlightEntity(
    @PrimaryKey
    val id: String,
    val sessionId: String,
    val startTime: Int,
    val endTime: Int,
    val note: String,
    val category: String,
    val text: String,
    val createdAt: Long,
    val updatedAt: Long
)