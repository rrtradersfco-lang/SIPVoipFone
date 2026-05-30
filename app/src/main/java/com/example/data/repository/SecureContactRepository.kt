package com.example.data.repository

import com.example.data.database.SecureContactDao
import com.example.data.entity.SecureContact
import kotlinx.coroutines.flow.Flow

class SecureContactRepository(private val secureContactDao: SecureContactDao) {
    val allContacts: Flow<List<SecureContact>> = secureContactDao.getAllContacts()
    val favoriteContacts: Flow<List<SecureContact>> = secureContactDao.getFavoriteContacts()

    suspend fun insertContact(contact: SecureContact): Long = secureContactDao.insertContact(contact)

    suspend fun updateContact(contact: SecureContact) = secureContactDao.updateContact(contact)

    suspend fun deleteContact(contact: SecureContact) = secureContactDao.deleteContact(contact)

    suspend fun getContactById(id: Int): SecureContact? = secureContactDao.getContactById(id)

    suspend fun getContactBySip(sipAddress: String): SecureContact? = secureContactDao.getContactBySip(sipAddress)

    suspend fun updateSasVerificationStatus(id: Int, verified: Boolean) = secureContactDao.updateSasVerificationStatus(id, verified)
}
