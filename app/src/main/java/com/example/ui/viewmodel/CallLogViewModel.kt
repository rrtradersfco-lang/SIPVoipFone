package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.entity.CallLogEntry
import com.example.data.entity.SecurityAuditLog
import com.example.data.repository.CallLogRepository
import com.example.data.repository.SecurityAuditRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CallLogViewModel(
    private val callLogRepository: CallLogRepository,
    private val securityAuditRepository: SecurityAuditRepository
) : ViewModel() {

    val allCallLogs: StateFlow<List<CallLogEntry>> = callLogRepository.allCallLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val securityLogs: StateFlow<List<SecurityAuditLog>> = securityAuditRepository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentSecurityLogs: StateFlow<List<SecurityAuditLog>> = securityAuditRepository.getRecentLogs(25)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun clearHistory() {
        viewModelScope.launch {
            callLogRepository.clearAllCallLogs()
        }
    }

    fun deleteLog(log: CallLogEntry) {
        viewModelScope.launch {
            callLogRepository.deleteCallLog(log)
        }
    }

    fun clearSecurityLogs() {
        viewModelScope.launch {
            securityAuditRepository.clearLogs()
            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "SYSTEM",
                    message = "Security Audit logs cleared by operator.",
                    severity = "WARNING"
                )
            )
        }
    }

    fun addManualAudit(type: String, msg: String, level: String) {
        viewModelScope.launch {
            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = type,
                    message = msg,
                    severity = level
                )
            )
        }
    }

    class Factory(
        private val callLogRepository: CallLogRepository,
        private val securityAuditRepository: SecurityAuditRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CallLogViewModel::class.java)) {
                return CallLogViewModel(callLogRepository, securityAuditRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
