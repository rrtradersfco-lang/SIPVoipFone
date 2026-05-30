package com.example.data.database

import androidx.room.*
import com.example.data.entity.SecurityAuditLog
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityAuditDao {
    @Query("SELECT * FROM security_audit_logs ORDER BY timestamp DESC")
    fun getAllSecurityLogs(): Flow<List<SecurityAuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SecurityAuditLog): Long

    @Query("DELETE FROM security_audit_logs")
    suspend fun clearLogs()

    @Query("SELECT * FROM security_audit_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int): Flow<List<SecurityAuditLog>>
}
