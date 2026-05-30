package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sip_accounts")
data class SipAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val accountName: String,
    val username: String,
    val password: String,
    val domain: String,
    val authName: String = "",
    val transport: String = "TLS", // UDP, TCP, TLS
    val outboundProxy: String = "",
    val srtpEnabled: Boolean = true,
    val zrtpEnabled: Boolean = true,
    val isActive: Boolean = false
)
