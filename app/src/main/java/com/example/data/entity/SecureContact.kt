package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "secure_contacts")
data class SecureContact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val displayName: String,
    val sipAddress: String,
    val phoneNumber: String = "",
    val email: String = "",
    val isFavorite: Boolean = false,
    val customSrtpRequired: Boolean = true,
    val sasVerified: Boolean = false
)
