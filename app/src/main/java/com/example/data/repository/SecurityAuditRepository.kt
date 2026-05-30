package com.example.data.repository

import com.example.data.database.SecurityAuditDao
import com.example.data.entity.SecurityAuditLog
import kotlinx.coroutines.flow.Flow

class SecurityAuditRepository(private val securityAuditDao: SecurityAuditDao) {
    val allLogs: Flow<List<SecurityAuditLog>> = securityAuditDao.getAllSecurityLogs()

    suspend fun insertLog(log: SecurityAuditLog): Long = securityAuditDao.insertLog(log)

    suspend fun clearLogs() = securityAuditDao.clearLogs()

    fun getRecentLogs(limit: Int): Flow<List<SecurityAuditLog>> = securityAuditDao.getRecentLogs(limit)
}
