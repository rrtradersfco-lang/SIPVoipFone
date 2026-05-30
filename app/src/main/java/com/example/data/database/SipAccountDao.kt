package com.example.data.database

import androidx.room.*
import com.example.data.entity.SipAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface SipAccountDao {
    @Query("SELECT * FROM sip_accounts ORDER BY id DESC")
    fun getAllAccounts(): Flow<List<SipAccount>>

    @Query("SELECT * FROM sip_accounts WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveAccount(): SipAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: SipAccount): Long

    @Update
    suspend fun updateAccount(account: SipAccount)

    @Delete
    suspend fun deleteAccount(account: SipAccount)

    @Query("UPDATE sip_accounts SET isActive = 0 WHERE id != :activeId")
    suspend fun deactivateOthers(activeId: Int)

    @Transaction
    suspend fun setActiveAccount(id: Int) {
        val account = getAccountById(id)
        if (account != null) {
            updateAccount(account.copy(isActive = true))
            deactivateOthers(id)
        }
    }

    @Query("SELECT * FROM sip_accounts WHERE id = :id")
    suspend fun getAccountById(id: Int): SipAccount?
}
