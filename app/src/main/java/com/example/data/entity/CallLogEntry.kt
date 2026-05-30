package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "call_logs")
data class CallLogEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sipAddress: String,
    val displayName: String,
    val direction: String, // INCOMING, OUTGOING, MISSED
    val timestamp: Long = System.currentTimeMillis(),
    val duration: Long = 0L, // in seconds
    val isSecure: Boolean = true,
    val securityDetails: String = ""
)
