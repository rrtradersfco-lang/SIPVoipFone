package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.engine.CallState
import com.example.data.engine.NetworkTelemetry
import com.example.ui.theme.*

@Composable
fun ActiveCallScreen(
    callState: CallState,
    telemetry: NetworkTelemetry,
    onAnswerCall: () -> Unit,
    onRejectCall: () -> Unit,
    onHangUp: () -> Unit,
    onVerifySas: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleHold: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        when (callState) {
            is CallState.Idle -> {
                // Should not happen, but return placeholder
                Text("Secure VoIP Terminal Ready", color = Color.Gray, modifier = Modifier.testTag("call_idle_placeholder"))
            }

            is CallState.OutgoingCalling -> {
                OutgoingCallingView(
                    sipAddress = callState.sipAddress,
                    displayName = callState.name,
                    onHangUp = onHangUp
                )
            }

            is CallState.IncomingRinging -> {
                IncomingRingingView(
                    sipAddress = callState.sipAddress,
                    displayName = callState.name,
                    onAnswerCall = onAnswerCall,
                    onRejectCall = onRejectCall
                )
            }

            is CallState.ZrtpHandshake -> {
                ZrtpHandshakeView(
                    phase = callState.phase,
                    percent = callState.stepPercent,
                    onHangUp = onHangUp
                )
            }

            is CallState.Connected -> {
                ConnectedCallView(
                    state = callState,
                    telemetry = telemetry,
                    onVerifySas = onVerifySas,
                    onToggleMute = onToggleMute,
                    onToggleSpeaker = onToggleSpeaker,
                    onToggleHold = onToggleHold,
                    onHangUp = onHangUp
                )
            }

            is CallState.Disconnected -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(WarningRed.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CallEnd, contentDescription = "Call Ended", tint = WarningRed, modifier = Modifier.size(36.dp))
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "DISCONNECTED",
                        color = WarningRed,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.testTag("disconnected_state_text")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        callState.reason,
                        color = TextSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun OutgoingCallingView(
    sipAddress: String,
    displayName: String,
    onHangUp: () -> Unit
) {
    // Infinite rotation for signaling status
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .border(2.dp, CryptCyan.copy(alpha = alphaAnim), CircleShape)
                    .background(CryptCardSurface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.NetworkCheck,
                    contentDescription = "Signaling enroute",
                    tint = CryptCyan,
                    modifier = Modifier.size(50.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "SECURING OUTBOUND LINK",
                fontFamily = FontFamily.Monospace,
                color = CryptCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                displayName,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                sipAddress,
                color = Color.Gray,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Surface(
            color = CryptCardSurface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    color = CryptCyan,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Sending SIPS invite with SRTP keys...",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        IconButton(
            onClick = onHangUp,
            modifier = Modifier
                .padding(bottom = 36.dp)
                .size(72.dp)
                .background(WarningRed, CircleShape)
                .testTag("hangup_outgoing_button")
        ) {
            Icon(Icons.Filled.CallEnd, contentDescription = "Cancel Call", tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun IncomingRingingView(
    sipAddress: String,
    displayName: String,
    onAnswerCall: () -> Unit,
    onRejectCall: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(CryptGreen.copy(alpha = 0.12f), CircleShape)
                    .border(2.dp, CryptGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PhoneInTalk,
                    contentDescription = "Inbound connection link",
                    tint = CryptGreen,
                    modifier = Modifier.size(50.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "INBOUND SECURE REQUEST",
                fontFamily = FontFamily.Monospace,
                color = CryptGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                displayName,
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                sipAddress,
                color = TextSecondary,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CryptCardSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, contentDescription = "Secured signaling type", tint = CryptGreen, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SIPS (TLS) Handshake Active", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Answering this session will negotiate keys over ZRTP Diffie-Hellman to anchor private audio lines.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        Row(
            modifier = Modifier
                .padding(bottom = 36.dp)
                .fillMaxWidth(0.85f),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                onClick = onRejectCall,
                modifier = Modifier
                    .size(72.dp)
                    .background(WarningRed, CircleShape)
                    .testTag("reject_incoming_button")
            ) {
                Icon(Icons.Filled.CallEnd, contentDescription = "Reject Call", tint = Color.White, modifier = Modifier.size(32.dp))
            }

            IconButton(
                onClick = onAnswerCall,
                modifier = Modifier
                    .size(72.dp)
                    .background(CryptGreen, CircleShape)
                    .testTag("answer_incoming_button")
            ) {
                Icon(Icons.Filled.Phone, contentDescription = "Answer Call Securely", tint = Color(0xFF0F172A), modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun ZrtpHandshakeView(
    phase: String,
    percent: Float,
    onHangUp: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(CryptCyan.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.LockPerson,
                    contentDescription = "ZRTP cryptographic keys exchange",
                    tint = CryptCyan,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "ZRTP SECURE LOCKING",
                fontFamily = FontFamily.Monospace,
                color = CryptCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "M-K Cryptographic Negotiator",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            LinearProgressIndicator(
                progress = { percent },
                color = CryptGreen,
                trackColor = CryptCardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                phase,
                fontSize = 13.sp,
                color = CryptGreen,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
        }

        IconButton(
            onClick = onHangUp,
            modifier = Modifier
                .padding(bottom = 36.dp)
                .size(72.dp)
                .background(WarningRed, CircleShape)
        ) {
            Icon(Icons.Filled.CallEnd, contentDescription = "Abort Keys Negotiation", tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun ConnectedCallView(
    state: CallState.Connected,
    telemetry: NetworkTelemetry,
    onVerifySas: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleHold: () -> Unit,
    onHangUp: () -> Unit
) {
    // Standard Call duration logic
    var currentTime by remember { mutableStateOf(0L) }
    LaunchedEffect(state.startTime) {
        while (true) {
            currentTime = (System.currentTimeMillis() - state.startTime) / 1000
            kotlinx.coroutines.delay(1000)
        }
    }

    val mins = currentTime / 60
    val secs = currentTime % 60
    val durationText = String.format("%02d:%02d", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top caller info block
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        if (state.isOnHold) AlertOrange.copy(alpha = 0.15f) else CryptGreen.copy(alpha = 0.12f),
                        RoundedCornerShape(50.dp)
                    )
                    .border(
                        1.dp,
                        if (state.isOnHold) AlertOrange else CryptGreen,
                        RoundedCornerShape(50.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    if (state.isOnHold) Icons.Default.PauseCircle else Icons.Default.VerifiedUser,
                    contentDescription = "Security Active Lock",
                    tint = if (state.isOnHold) AlertOrange else CryptGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isOnHold) "CALL ON HOLD" else "LINE SECURE (SRTP)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (state.isOnHold) AlertOrange else CryptGreen,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = state.displayName,
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = state.sipAddress,
                color = TextSecondary,
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = durationText,
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.testTag("call_duration_text")
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Cryptographic security SAS validation board
        Card(
            colors = CardDefaults.cardColors(containerColor = CryptCardSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Key,
                            contentDescription = "SAS Key icon",
                            tint = CryptGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "ZRTP VERIFICATION KEY",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    if (state.sasVerified) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Check, contentDescription = "Verified key matches", tint = CryptGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("FULLY RECOGNIZED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CryptGreen, fontFamily = FontFamily.Monospace)
                        }
                    } else {
                        Text("KEY NOT CONFIRMED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AlertOrange, fontFamily = FontFamily.Monospace)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Short Authentication String displays elegantly
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianBackground, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        state.sas.uppercase(),
                        color = if (state.sasVerified) CryptGreen else CryptCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!state.sasVerified) {
                    Button(
                        onClick = onVerifySas,
                        colors = ButtonDefaults.buttonColors(containerColor = CryptCyan.copy(alpha = 0.15f), contentColor = CryptCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_sas_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "SAS Confirm key match", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("CONFIRM KEY MATCHES SENDER", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .background(CryptGreen.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = "Locked identities", tint = CryptGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Secured identity verified & locked to device.",
                            fontSize = 11.sp,
                            color = CryptGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom layout cipher
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("CIPHER SUITE:", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                    Text(state.cipher, fontSize = 11.sp, color = CryptCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interconnected Real-time VoIP Telemetry Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = CryptCardSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.SignalCellularAlt,
                        contentDescription = "Active voice packet stream statistics",
                        tint = CryptCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "LIVE COMMS NET-METRICS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val rowData = listOf(
                    "PACKETS SENT" to "${telemetry.packetCount}",
                    "LATENCY / JITTER" to "${telemetry.latencyMs} ms / ${telemetry.jitterMs} ms",
                    "PACKETS DROPPED" to "${telemetry.packetLossPercent}%",
                    "AUDIO CODEC" to telemetry.codec
                )

                for (item in rowData) {
                    Row(
                        modifier = Modifier
                            .fillPaddingVertical(4.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(item.first, fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                        Text(item.second, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // VoIP Hardware Controllers Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mute Hardware Toggle
            MuteToggle(isMuted = state.isMuted, onMuteToggle = onToggleMute)

            // Hold Connection Toggle
            HoldToggle(isOnHold = state.isOnHold, onHoldToggle = onToggleHold)

            // Speaker Toggle
            SpeakerToggle(isSpeakerOn = state.isSpeakerOn, onSpeakerToggle = onToggleSpeaker)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Large tactical Red Hangup Button
        Button(
            onClick = onHangUp,
            colors = ButtonDefaults.buttonColors(containerColor = WarningRed),
            shape = CircleShape,
            modifier = Modifier
                .size(72.dp)
                .testTag("hangup_button"),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(Icons.Filled.CallEnd, contentDescription = "Hang Up Secure Call", tint = Color.White, modifier = Modifier.size(32.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun MuteToggle(isMuted: Boolean, onMuteToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .background(if (isMuted) CryptCyan.copy(alpha = 0.15f) else CryptCardSurface, CircleShape)
            .border(
                1.dp,
                if (isMuted) CryptCyan else BorderColor,
                CircleShape
            )
            .clip(CircleShape)
            .clickable(onClick = onMuteToggle)
            .testTag("mute_toggle_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
            contentDescription = "Mute audio stream",
            tint = if (isMuted) CryptCyan else TextPrimary
        )
    }
}

@Composable
fun SpeakerToggle(isSpeakerOn: Boolean, onSpeakerToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .background(if (isSpeakerOn) CryptCyan.copy(alpha = 0.15f) else CryptCardSurface, CircleShape)
            .border(
                1.dp,
                if (isSpeakerOn) CryptCyan else BorderColor,
                CircleShape
            )
            .clip(CircleShape)
            .clickable(onClick = onSpeakerToggle)
            .testTag("speaker_toggle_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isSpeakerOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeMute,
            contentDescription = "Speaker audio output toggle",
            tint = if (isSpeakerOn) CryptCyan else TextPrimary
        )
    }
}

@Composable
fun HoldToggle(isOnHold: Boolean, onHoldToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .background(if (isOnHold) AlertOrange.copy(alpha = 0.15f) else CryptCardSurface, CircleShape)
            .border(
                1.dp,
                if (isOnHold) AlertOrange else BorderColor,
                CircleShape
            )
            .clip(CircleShape)
            .clickable(onClick = onHoldToggle)
            .testTag("hold_toggle_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isOnHold) Icons.Filled.PlayArrow else Icons.Filled.Pause,
            contentDescription = "Hold VoIP connection toggle",
            tint = if (isOnHold) AlertOrange else TextPrimary
        )
    }
}

@Composable
fun Modifier.fillPaddingVertical(dp: androidx.compose.ui.unit.Dp): Modifier = this.padding(vertical = dp)
