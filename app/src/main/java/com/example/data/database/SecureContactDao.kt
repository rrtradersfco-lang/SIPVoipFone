package com.example.data.database

import androidx.room.*
import com.example.data.entity.SecureContact
import kotlinx.coroutines.flow.Flow

@Dao
interface SecureContactDao {
    @Query("SELECT * FROM secure_contacts ORDER BY displayName ASC")
    fun getAllContacts(): Flow<List<SecureContact>>

    @Query("SELECT * FROM secure_contacts WHERE isFavorite = 1 ORDER BY displayName ASC")
    fun getFavoriteContacts(): Flow<List<SecureContact>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: SecureContact): Long

    @Update
    suspend fun updateContact(contact: SecureContact)

    @Delete
    suspend fun deleteContact(contact: SecureContact)

    @Query("SELECT * FROM secure_contacts WHERE id = :id")
    suspend fun getContactById(id: Int): SecureContact?

    @Query("SELECT * FROM secure_contacts WHERE sipAddress = :sipAddress LIMIT 1")
    suspend fun getContactBySip(sipAddress: String): SecureContact?

    @Query("UPDATE secure_contacts SET sasVerified = :verified WHERE id = :id")
    suspend fun updateSasVerificationStatus(id: Int, verified: Boolean)
}
