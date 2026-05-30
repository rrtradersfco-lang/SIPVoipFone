package com.example.data.engine

sealed class SipRegistrationState {
    object Unregistered : SipRegistrationState()
    object Registering : SipRegistrationState()
    data class Registered(val server: String, val username: String) : SipRegistrationState()
    data class Failed(val error: String) : SipRegistrationState()
}

sealed class CallState {
    object Idle : CallState()
    data class OutgoingCalling(val sipAddress: String, val name: String) : CallState()
    data class IncomingRinging(val sipAddress: String, val name: String) : CallState()
    data class ZrtpHandshake(val phase: String, val stepPercent: Float) : CallState()
    data class Connected(
        val sipAddress: String,
        val displayName: String,
        val startTime: Long,
        val isMuted: Boolean = false,
        val isSpeakerOn: Boolean = false,
        val isOnHold: Boolean = false,
        val sas: String = "peach - azure",
        val sasVerified: Boolean = false,
        val cipher: String = "AES-256 / SHA-256 / DH-3072"
    ) : CallState()
    data class Disconnected(val reason: String) : CallState()
}

data class NetworkTelemetry(
    val packetCount: Int = 0,
    val jitterMs: Double = 1.2,
    val latencyMs: Int = 18,
    val packetLossPercent: Double = 0.0,
    val codec: String = "OPUS @ 48kHz, 40kbps"
)
