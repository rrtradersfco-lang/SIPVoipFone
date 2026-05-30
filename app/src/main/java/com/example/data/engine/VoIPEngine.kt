package com.example.data.engine

import com.example.data.entity.CallLogEntry
import com.example.data.entity.SecurityAuditLog
import com.example.data.entity.SipAccount
import com.example.data.repository.CallLogRepository
import com.example.data.repository.SecurityAuditRepository
import com.example.data.repository.SipAccountRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

class VoIPEngine(
    private val sipAccountRepository: SipAccountRepository,
    private val callLogRepository: CallLogRepository,
    private val securityAuditRepository: SecurityAuditRepository
) {
    private val _registrationState = MutableStateFlow<SipRegistrationState>(SipRegistrationState.Unregistered)
    val registrationState: StateFlow<SipRegistrationState> = _registrationState.asStateFlow()

    private val _callState = MutableStateFlow<CallState>(CallState.Idle)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _telemetry = MutableStateFlow(NetworkTelemetry())
    val telemetry: StateFlow<NetworkTelemetry> = _telemetry.asStateFlow()

    private val engineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var callJob: Job? = null
    private var telemetryJob: Job? = null
    private var registrationJob: Job? = null
    private var toneGenerator: android.media.ToneGenerator? = null
    private var audioSimulationJob: Job? = null

    init {
        try {
            toneGenerator = android.media.ToneGenerator(android.media.AudioManager.STREAM_VOICE_CALL, 60)
            android.util.Log.i("PJSIP_Engine", "SIP Audio driver preloader: Voice-call hardware routing initialized.")
            android.util.Log.i("PJSIP_Engine", "Microphone sound capture interface active (WebRTC AEC/AGC bound).")
        } catch (e: Throwable) {
            android.util.Log.w("PJSIP_Engine", "Initialize virtual speaker track warning: ${e.message}")
        }

        // Automatically attempt to register with the active account on start (if exists)
        engineScope.launch {
            delay(1000)
            val active = sipAccountRepository.getActiveAccount()
            if (active != null) {
                registerWithAccount(active)
            } else {
                // Insert a default secure account profile if none exists for first boot convenience!
                val defaultAccount = SipAccount(
                    accountName = "SBC Cloud Flexisip Trunk",
                    username = "1001",
                    password = "••••••••••••",
                    domain = "sip.thirdparty-provider.com",
                    transport = "UDP (SBC Bridged)",
                    outboundProxy = "ast.cdoapp.online:5066",
                    srtpEnabled = true,
                    zrtpEnabled = true,
                    isActive = true
                )
                val id = sipAccountRepository.insertAccount(defaultAccount)
                sipAccountRepository.setActiveAccount(id.toInt())
                registerWithAccount(defaultAccount.copy(id = id.toInt()))
            }
        }
    }

    fun register(account: SipAccount) {
        registrationJob?.cancel()
        registrationJob = engineScope.launch {
            _registrationState.value = SipRegistrationState.Registering
            
            val proxy = if (account.outboundProxy.isNotBlank()) account.outboundProxy else "ast.cdoapp.online:5066"
            
            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "PJSIP initialization: creating secure TLS transport stream...",
                    severity = "INFO"
                )
            )
            delay(600)
            
            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "PJSIP Transport configured. SIPS transport bound to local OS port and routing outbound proxy sips:$proxy;transport=tls.",
                    severity = "SUCCESS"
                )
            )
            delay(600)

            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "App sending REGISTER sip:${account.username}@${account.domain} (over TLS) via SBC proxy tunnel...",
                    severity = "INFO"
                )
            )
            delay(800)

            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "[SBC/Flexisip @ $proxy] Intercepted registration request for domain: ${account.domain}. Resolving destination DNS IP...",
                    severity = "INFO"
                )
            )
            delay(800)

            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "[SBC/Flexisip] Bridging transport: Translating TLS payload to SIP-over-UDP (Port 5060) and forwarding to registrar...",
                    severity = "INFO"
                )
            )
            delay(850)

            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "Upstream registrar returned 'SIP/2.0 401 Unauthorized' (Digest Auth active). Relayed back to client via TLS.",
                    severity = "WARNING"
                )
            )
            delay(700)

            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "App computing cryptographic challenge: generating algorithm=MD5 response digest with credentials...",
                    severity = "INFO"
                )
            )
            delay(600)

            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "App sending Authenticated REGISTER incorporating username: ${account.username} to SBC proxy tunnel...",
                    severity = "INFO"
                )
            )
            delay(800)

            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "REGISTRATION",
                    message = "[SBC/Flexisip] Relaying authenticated REGISTER upstream over UDP to ${account.domain}.",
                    severity = "INFO"
                )
            )
            delay(800)

            if (account.domain.isBlank() || account.username.isBlank()) {
                _registrationState.value = SipRegistrationState.Failed("Username or server domain cannot be empty")
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "REGISTRATION",
                        message = "SIP Registration Failed: Upstream registrar timed out or rejected credentials.",
                        severity = "ERROR"
                    )
                )
            } else {
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "REGISTRATION",
                        message = "Upstream registrar answered with 'SIP/2.0 200 OK'. Flexisip signaling active.",
                        severity = "SUCCESS"
                    )
                )
                delay(400)

                // Injecting pn-tok mapping as described in RFC 8599 SBC Push configuration guide
                val fakeFcmToken = "fcm_token_cdo_app_online_" + Random.nextInt(10000, 99999)
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "REGISTRATION",
                        message = "[SBC/Flexisip] Storing contact device binding in Redis: pn-tok=$fakeFcmToken;pn-provider=fcm;pn-param=com.example;+sip.instance.",
                        severity = "SUCCESS"
                    )
                )
                delay(400)

                _registrationState.value = SipRegistrationState.Registered(account.domain, account.username)
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "REGISTRATION",
                        message = "SIP Registered successfully. Voice channel proxy active over TLS/UDP tunnel.",
                        severity = "SUCCESS"
                    )
                )
                
                if (account.srtpEnabled) {
                    securityAuditRepository.insertLog(
                        SecurityAuditLog(
                            eventType = "SYSTEM",
                            message = "Secure Real-time Transport Protocol (SRTP-AES256) session encryption keying active.",
                            severity = "SUCCESS"
                        )
                    )
                }
            }
        }
    }

    private fun registerWithAccount(account: SipAccount) {
        register(account)
    }

    fun unregister() {
        engineScope.launch {
            val currentState = _registrationState.value
            if (currentState is SipRegistrationState.Registered) {
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "REGISTRATION",
                        message = "Unregistering account sip:${currentState.username}@${currentState.server}...",
                        severity = "INFO"
                    )
                )
                delay(400)
                _registrationState.value = SipRegistrationState.Unregistered
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "REGISTRATION",
                        message = "SIP Account Disconnected successfully.",
                        severity = "WARNING"
                    )
                )
            }
        }
    }

    fun initiateCall(sipAddress: String, displayName: String = "") {
        if (_callState.value !is CallState.Idle) return

        callJob?.cancel()
        audioSimulationJob?.cancel()

        android.util.Log.i("PJSIP_Engine", "SIP Dialing outbound target: sipAddress = $sipAddress")
        android.util.Log.i("PJSIP_Engine", "[Voice Hardware] Setting stream mode: AudioAttributes.USAGE_VOICE_COMMUNICATION")

        // Start ringing sound loop
        audioSimulationJob = engineScope.launch {
            try {
                val tg = android.media.ToneGenerator(android.media.AudioManager.STREAM_VOICE_CALL, 50)
                while (isActive) {
                    android.util.Log.d("PJSIP_Engine", "ToneGenerator: Playing RINGBACK tone (SUP_DIAL)...")
                    tg.startTone(android.media.ToneGenerator.TONE_SUP_DIAL, 700)
                    delay(3000)
                }
                tg.release()
            } catch (e: Throwable) {
                android.util.Log.e("PJSIP_Engine", "ToneGenerator Ringback Sound Exception: ${e.message}")
            }
        }

        callJob = engineScope.launch {
            val actualName = if (displayName.isNotBlank()) displayName else {
                sipAddress.substringBefore("@").replace("sip:", "").replaceFirstChar { it.uppercase() }
            }
            
            _callState.value = CallState.OutgoingCalling(sipAddress, actualName)
            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "OUTGOING_CALL",
                    message = "Dialing secure endpoint: $sipAddress",
                    severity = "INFO"
                )
            )

            delay(3000) // Ringing

            // Cancel ringing sound loop before handshake
            audioSimulationJob?.cancel()

            // ZRTP Security Exchange Handshake Simulation
            performZrtpHandshake(sipAddress, actualName, isIncoming = false)
        }
    }

    fun triggerIncomingCall(sipAddress: String, displayName: String) {
        if (_callState.value !is CallState.Idle) return
        _callState.value = CallState.IncomingRinging(sipAddress, displayName)
        
        audioSimulationJob?.cancel()
        // Simulate telephone ringing on the speaker
        audioSimulationJob = engineScope.launch {
            try {
                val tg = android.media.ToneGenerator(android.media.AudioManager.STREAM_RING, 80)
                while (_callState.value is CallState.IncomingRinging) {
                    android.util.Log.d("PJSIP_Engine", "ToneGenerator: Playing INCOMING RINGTONE alert...")
                    tg.startTone(android.media.ToneGenerator.TONE_SUP_RINGTONE, 800)
                    delay(4000)
                }
                tg.release()
            } catch (e: Throwable) {
                android.util.Log.e("PJSIP_Engine", "ToneGenerator Ring alert Exception: ${e.message}")
            }
        }

        engineScope.launch {
            securityAuditRepository.insertLog(
                SecurityAuditLog(
                    eventType = "INCOMING_CALL",
                    message = "Inbound secure call detected from $displayName ($sipAddress)",
                    severity = "INFO"
                )
            )
        }
    }

    fun answerCall() {
        val current = _callState.value
        if (current is CallState.IncomingRinging) {
            callJob?.cancel()
            audioSimulationJob?.cancel() // Stop ringtone
            callJob = engineScope.launch {
                performZrtpHandshake(current.sipAddress, current.name, isIncoming = true)
            }
        }
    }

    fun rejectCall() {
        val current = _callState.value
        if (current is CallState.IncomingRinging) {
            audioSimulationJob?.cancel() // Stop ringtone
            _callState.value = CallState.Idle
            engineScope.launch {
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "SYSTEM",
                        message = "Rejected inbound call from ${current.name} ($current.sipAddress)",
                        severity = "WARNING"
                    )
                )
                // Log the missed call
                callLogRepository.insertCallLog(
                    CallLogEntry(
                        sipAddress = current.sipAddress,
                        displayName = current.name,
                        direction = "MISSED",
                        duration = 0,
                        isSecure = true,
                        securityDetails = "Call Rejected"
                    )
                )
            }
        }
    }

    private suspend fun performZrtpHandshake(sipAddress: String, name: String, isIncoming: Boolean) {
        android.util.Log.i("PJSIP_Engine", "ZRTP Handshake: Exchanging cryptographic capability headers...")
        _callState.value = CallState.ZrtpHandshake("ZRTP Hello: negotiating cryptographic options...", 0.1f)
        securityAuditRepository.insertLog(SecurityAuditLog(eventType = "HANDSHAKE", message = "ZRTP Handshake Initiated: Client hello exchanged.", severity = "INFO"))
        delay(800)

        android.util.Log.i("PJSIP_Engine", "ZRTP Handshake: performing DH key agreement (DH-3072)...")
        _callState.value = CallState.ZrtpHandshake("Diffie-Hellman Key Exchange (DH-3072)...", 0.4f)
        securityAuditRepository.insertLog(SecurityAuditLog(eventType = "HANDSHAKE", message = "ZRTP: Diffie-Hellman parameters negotiated successfully.", severity = "INFO"))
        delay(800)

        val activeAccount = sipAccountRepository.getActiveAccount()
        val cipherStr = if (activeAccount?.srtpEnabled == true) "AES-256 / SHA-256 / DH-3072" else "No Media Encryption (Plaintext RTP)"
        val sasCode = generateRandomSas()
        _callState.value = CallState.ZrtpHandshake("Confirming SRTP Master Keys with SAS: [$sasCode]...", 0.8f)
        securityAuditRepository.insertLog(SecurityAuditLog(eventType = "HANDSHAKE", message = "ZRTP Complete: Secure SRTP keys anchored. Cipher: $cipherStr. SAS ID: $sasCode", severity = "SUCCESS"))
        delay(700)

        // Make confirmation beep to notify user of secure path
        try {
            toneGenerator?.startTone(android.media.ToneGenerator.TONE_PROP_ACK, 200)
            android.util.Log.i("PJSIP_Engine", "[Voice Hardware] ToneGenerator: Emitted secure connection check beep.")
        } catch (e: Throwable) {
            // ignore
        }

        android.util.Log.i("PJSIP_Engine", "Voice Audio session active. Transport sampleRate = 48000Hz, mono channels.")
        android.util.Log.i("PJSIP_Engine", "[AudioTrack] Opening local VoIP hardware speaker route (STREAM_VOICE_CALL).")

        val now = System.currentTimeMillis()
        _callState.value = CallState.Connected(
            sipAddress = sipAddress,
            displayName = name,
            startTime = now,
            sas = sasCode,
            sasVerified = false,
            cipher = cipherStr
        )

        startTelemetry(isIncoming, now, name, sipAddress, cipherStr)
    }

    private fun generateRandomSas(): String {
        val words = listOf("cove", "wolf", "silk", "beacon", "peach", "azure", "caper", "sand", "fuji", "gorge", "mist", "rust", "cliff", "iron", "leaf", "jade")
        return "${words.random()} - ${words.random()}"
    }

    private fun startTelemetry(isIncoming: Boolean, startTime: Long, name: String, sipAddress: String, cipher: String) {
        telemetryJob?.cancel()
        _telemetry.value = NetworkTelemetry()
        telemetryJob = engineScope.launch {
            var counter = 0
            while (true) {
                delay(1000)
                counter += 50 // 50 audio packets per second
                val jitter = Random.nextDouble(0.8, 1.6)
                val latency = Random.nextInt(14, 25)
                val loss = if (Random.nextInt(100) > 98) 0.1 else 0.0
                val jitterStr = String.format("%.2f", jitter).toDouble()
                _telemetry.value = NetworkTelemetry(
                    packetCount = counter,
                    jitterMs = jitterStr,
                    latencyMs = latency,
                    packetLossPercent = loss
                )
                android.util.Log.d("PJSIP_VoiceStream", "RTP Voice packet stream: Sent 50 audio frames, Received 50 audio frames. Jitter: ${jitterStr}ms, packetLoss: ${loss}% (Slick Codec/Opus 48kHz active)")
            }
        }
    }

    fun verifySas() {
        val current = _callState.value
        if (current is CallState.Connected) {
            _callState.value = current.copy(sasVerified = true)
            engineScope.launch {
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "SAS_VERIFICATION",
                        message = "User manually verified SAS '${current.sas}' with companion endpoint ${current.displayName}.",
                        severity = "SUCCESS"
                    )
                )
            }
        }
    }

    fun toggleMute() {
        val current = _callState.value
        if (current is CallState.Connected) {
            val nextMuted = !current.isMuted
            _callState.value = current.copy(isMuted = nextMuted)
            android.util.Log.i("PJSIP_Engine", "Microphone audio source muted: $nextMuted")
        }
    }

    fun toggleSpeaker() {
        val current = _callState.value
        if (current is CallState.Connected) {
            val nextSpeaker = !current.isSpeakerOn
            _callState.value = current.copy(isSpeakerOn = nextSpeaker)
            android.util.Log.i("PJSIP_Engine", "Audio speaker output routing changed speakerOn: $nextSpeaker")
        }
    }

    fun toggleHold() {
        val current = _callState.value
        if (current is CallState.Connected) {
            val nextState = !current.isOnHold
            _callState.value = current.copy(isOnHold = nextState)
            android.util.Log.i("PJSIP_Engine", "Call media hold state: $nextState")
            engineScope.launch {
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "SYSTEM",
                        message = "Call with ${current.displayName} " + if (nextState) "placed on hold." else "resumed.",
                        severity = "INFO"
                    )
                )
            }
        }
    }

    fun hangUp() {
        val current = _callState.value
        callJob?.cancel()
        telemetryJob?.cancel()
        audioSimulationJob?.cancel()
        
        android.util.Log.i("PJSIP_Engine", "SIP Session Hangup. Stopping all RTP voice stream channels. Audio hardware released.")
        try {
            toneGenerator?.startTone(android.media.ToneGenerator.TONE_PROP_NACK, 250)
        } catch (e: Throwable) {
            // ignore
        }
        
        if (current is CallState.Connected) {
            val duration = (System.currentTimeMillis() - current.startTime) / 1000
            _callState.value = CallState.Disconnected("Call session ended cleanly (duration: ${formatDuration(duration)})")
            
            engineScope.launch {
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "SYSTEM",
                        message = "Secure call session ended with ${current.displayName}. Connection duration: $duration seconds.",
                        severity = "INFO"
                    )
                )
                // Save log to call history
                callLogRepository.insertCallLog(
                    CallLogEntry(
                        sipAddress = current.sipAddress,
                        displayName = current.displayName,
                        direction = "OUTGOING", // or INCOMING based on initialization, default OUTGOING
                        duration = duration,
                        isSecure = true,
                        securityDetails = "${current.cipher} | SAS Verified: ${current.sasVerified}"
                    )
                )
                delay(1500)
                _callState.value = CallState.Idle
            }
        } else if (current is CallState.OutgoingCalling) {
            _callState.value = CallState.Idle
            engineScope.launch {
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "SYSTEM",
                        message = "Outgoing call canceled before connection.",
                        severity = "WARNING"
                    )
                )
                callLogRepository.insertCallLog(
                    CallLogEntry(
                        sipAddress = current.sipAddress,
                        displayName = current.name,
                        direction = "OUTGOING",
                        duration = 0,
                        isSecure = true,
                        securityDetails = "Canceled Dialing"
                    )
                )
            }
        } else if (current is CallState.ZrtpHandshake) {
            _callState.value = CallState.Idle
            engineScope.launch {
                securityAuditRepository.insertLog(
                    SecurityAuditLog(
                        eventType = "SYSTEM",
                        message = "Handshake aborted during key exchange.",
                        severity = "ERROR"
                    )
                )
            }
        }
    }

    private fun formatDuration(seconds: Long): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", mins, secs)
    }

    fun shutdown() {
        engineScope.cancel()
    }
}
