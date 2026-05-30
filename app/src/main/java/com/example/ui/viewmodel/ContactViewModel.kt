package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.SecureContact
import com.example.data.repository.SecureContactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ContactViewModel(
    private val secureContactRepository: SecureContactRepository
) : ViewModel() {

    val allContacts: StateFlow<List<SecureContact>> = secureContactRepository.allContacts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteContacts: StateFlow<List<SecureContact>> = secureContactRepository.favoriteContacts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addContact(displayName: String, sipAddress: String, phoneNumber: String = "", email: String = "", isFavorite: Boolean = false, srtpRequired: Boolean = true) {
        viewModelScope.launch {
            val contact = SecureContact(
                displayName = displayName,
                sipAddress = sipAddress,
                phoneNumber = phoneNumber,
                email = email,
                isFavorite = isFavorite,
                customSrtpRequired = srtpRequired
            )
            secureContactRepository.insertContact(contact)
        }
    }

    fun updateContact(contact: SecureContact) {
        viewModelScope.launch {
            secureContactRepository.updateContact(contact)
        }
    }

    fun deleteContact(contact: SecureContact) {
        viewModelScope.launch {
            secureContactRepository.deleteContact(contact)
        }
    }

    fun setSasVerified(id: Int, verified: Boolean) {
        viewModelScope.launch {
            secureContactRepository.updateSasVerificationStatus(id, verified)
        }
    }

    init {
        // Prepopulate with a couple of secure contact stubs for first run convenience!
        viewModelScope.launch {
            delay(1000)
            if (secureContactRepository.getContactBySip("sip:alice@secure.voip") == null) {
                secureContactRepository.insertContact(
                    SecureContact(
                        displayName = "Alice Vance (CISO)",
                        sipAddress = "sip:alice@secure.voip",
                        phoneNumber = "+1-555-0101",
                        email = "alice.vance@security.corp",
                        isFavorite = true,
                        customSrtpRequired = true,
                        sasVerified = true
                    )
                )
            }
            if (secureContactRepository.getContactBySip("sip:bob@cryptonian.net") == null) {
                secureContactRepository.insertContact(
                    SecureContact(
                        displayName = "Bob Miller (Dev Lead)",
                        sipAddress = "sip:bob@cryptonian.net",
                        phoneNumber = "+1-555-0202",
                        email = "bob.miller@cryptonian.net",
                        isFavorite = false,
                        customSrtpRequired = true,
                        sasVerified = false
                    )
                )
            }
        }
    }

    class Factory(
        private val secureContactRepository: SecureContactRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ContactViewModel::class.java)) {
                return ContactViewModel(secureContactRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
