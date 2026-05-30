package com.example.data.database

import androidx.room.*
import com.example.data.entity.CallLogEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface CallLogDao {
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun getAllCallLogs(): Flow<List<CallLogEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(log: CallLogEntry): Long

    @Query("DELETE FROM call_logs")
    suspend fun clearAllCallLogs()

    @Delete
    suspend fun deleteCallLog(log: CallLogEntry)
}
