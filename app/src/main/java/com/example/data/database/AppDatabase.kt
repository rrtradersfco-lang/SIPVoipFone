package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.entity.CallLogEntry
import com.example.data.entity.SecureContact
import com.example.data.entity.SecurityAuditLog
import com.example.data.entity.SipAccount

@Database(
    entities = [
        SipAccount::class,
        SecureContact::class,
        CallLogEntry::class,
        SecurityAuditLog::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sipAccountDao(): SipAccountDao
    abstract fun secureContactDao(): SecureContactDao
    abstract fun callLogDao(): CallLogDao
    abstract fun securityAuditDao(): SecurityAuditDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mksoftphone_secure_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
