package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "security_audit_logs")
data class SecurityAuditLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: String, // REGISTRATION, HANDSHAKE, SAS_VERIFICATION, SYSTEM
    val message: String,
    val severity: String // INFO, WARNING, SUCCESS, ERROR
)
