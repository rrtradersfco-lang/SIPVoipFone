package com.example.data.repository

import com.example.data.database.SipAccountDao
import com.example.data.entity.SipAccount
import kotlinx.coroutines.flow.Flow

class SipAccountRepository(private val sipAccountDao: SipAccountDao) {
    val allAccounts: Flow<List<SipAccount>> = sipAccountDao.getAllAccounts()

    suspend fun getActiveAccount(): SipAccount? = sipAccountDao.getActiveAccount()

    suspend fun insertAccount(account: SipAccount): Long = sipAccountDao.insertAccount(account)

    suspend fun updateAccount(account: SipAccount) = sipAccountDao.updateAccount(account)

    suspend fun deleteAccount(account: SipAccount) = sipAccountDao.deleteAccount(account)

    suspend fun setActiveAccount(id: Int) = sipAccountDao.setActiveAccount(id)

    suspend fun getAccountById(id: Int): SipAccount? = sipAccountDao.getAccountById(id)
}
