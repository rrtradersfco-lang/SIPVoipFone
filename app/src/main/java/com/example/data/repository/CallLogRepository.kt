package com.example.data.repository

import com.example.data.database.CallLogDao
import com.example.data.entity.CallLogEntry
import kotlinx.coroutines.flow.Flow

class CallLogRepository(private val callLogDao: CallLogDao) {
    val allCallLogs: Flow<List<CallLogEntry>> = callLogDao.getAllCallLogs()

    suspend fun insertCallLog(log: CallLogEntry): Long = callLogDao.insertCallLog(log)

    suspend fun clearAllCallLogs() = callLogDao.clearAllCallLogs()

    suspend fun deleteCallLog(log: CallLogEntry) = callLogDao.deleteCallLog(log)
}
