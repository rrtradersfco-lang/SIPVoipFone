package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.engine.CallState
import com.example.data.engine.NetworkTelemetry
import com.example.data.engine.SipRegistrationState
import com.example.data.engine.VoIPEngine
import com.example.data.entity.SipAccount
import com.example.data.repository.SipAccountRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SipViewModel(
    private val sipAccountRepository: SipAccountRepository,
    private val voipEngine: VoIPEngine
) : ViewModel() {

    val registrationState: StateFlow<SipRegistrationState> = voipEngine.registrationState
    val callState: StateFlow<CallState> = voipEngine.callState
    val telemetry: StateFlow<NetworkTelemetry> = voipEngine.telemetry

    val allAccounts: StateFlow<List<SipAccount>> = sipAccountRepository.allAccounts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun registerAccount(account: SipAccount) {
        viewModelScope.launch {
            // Unregister first if registered
            voipEngine.unregister()
            // Mark as active in database
            sipAccountRepository.setActiveAccount(account.id)
            // Register through engine
            voipEngine.register(account)
        }
    }

    fun disconnect() {
        voipEngine.unregister()
    }

    fun makeCall(sipAddress: String, name: String = "") {
        voipEngine.initiateCall(sipAddress, name)
    }

    fun answerCall() {
        voipEngine.answerCall()
    }

    fun rejectCall() {
        voipEngine.rejectCall()
    }

    fun hangUp() {
        voipEngine.hangUp()
    }

    fun verifySas() {
        voipEngine.verifySas()
    }

    fun toggleMute() {
        voipEngine.toggleMute()
    }

    fun toggleSpeaker() {
        voipEngine.toggleSpeaker()
    }

    fun toggleHold() {
        voipEngine.toggleHold()
    }

    fun addSipAccount(account: SipAccount) {
        viewModelScope.launch {
            val id = sipAccountRepository.insertAccount(account)
            if (account.isActive) {
                sipAccountRepository.setActiveAccount(id.toInt())
                voipEngine.register(account.copy(id = id.toInt()))
            }
        }
    }

    fun deleteSipAccount(account: SipAccount) {
        viewModelScope.launch {
            sipAccountRepository.deleteAccount(account)
        }
    }

    fun simulateIncoming(sipAddress: String, name: String) {
        voipEngine.triggerIncomingCall(sipAddress, name)
    }

    class Factory(
        private val sipAccountRepository: SipAccountRepository,
        private val voipEngine: VoIPEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SipViewModel::class.java)) {
                return SipViewModel(sipAccountRepository, voipEngine) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
