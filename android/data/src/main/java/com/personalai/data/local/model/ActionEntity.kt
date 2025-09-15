package com.personalai.data.local.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "actions",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ActionEntity(
    @PrimaryKey
    val id: String,
    val sessionId: String,
    val type: String, // e.g., "create_task", "calendar_event"
    val payload: String, // JSON string
    val status: String, // e.g., "pending", "success", "failure"
    val createdAt: Long,
    val priority: Int,
    val dueDate: Long,
    val updatedAt: Long
)