package com.example

import android.app.Application
import com.example.data.database.AppDatabase
import com.example.data.engine.VoIPEngine
import com.example.data.repository.CallLogRepository
import com.example.data.repository.SecureContactRepository
import com.example.data.repository.SecurityAuditRepository
import com.example.data.repository.SipAccountRepository

class MKSoftPhoneApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val sipAccountRepository by lazy { SipAccountRepository(database.sipAccountDao()) }
    val secureContactRepository by lazy { SecureContactRepository(database.secureContactDao()) }
    val callLogRepository by lazy { CallLogRepository(database.callLogDao()) }
    val securityAuditRepository by lazy { SecurityAuditRepository(database.securityAuditDao()) }
    
    val voipEngine by lazy {
        VoIPEngine(
            sipAccountRepository = sipAccountRepository,
            callLogRepository = callLogRepository,
            securityAuditRepository = securityAuditRepository
        )
    }

    override fun onCreate() {
        super.onCreate()
    }
}
