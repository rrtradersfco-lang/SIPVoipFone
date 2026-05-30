package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CallLogEntry
import com.example.ui.theme.CryptCardSurface
import com.example.ui.theme.CryptCyan
import com.example.ui.theme.CryptGreen
import com.example.ui.theme.WarningRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CallHistoryScreen(
    callLogs: List<CallLogEntry>,
    onClearLogs: () -> Unit,
    onDeleteLog: (CallLogEntry) -> Unit,
    onRedial: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top session control bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "CALL LOG SESSIONS",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 16.sp
                )
                Text(
                    "${callLogs.size} recorded packets sessions",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            if (callLogs.isNotEmpty()) {
                IconButton(
                    onClick = onClearLogs,
                    modifier = Modifier.testTag("clear_history_button")
                ) {
                    Icon(
                        Icons.Filled.DeleteSweep,
                        contentDescription = "Wipe all session history logs",
                        tint = WarningRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (callLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Filled.History,
                        contentDescription = "Empty history placeholder",
                        tint = Color.DarkGray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "No Call Sessions",
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.testTag("empty_history_placeholder")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "All voice call connections will appear here.",
                        color = Color.DarkGray,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(callLogs) { log ->
                    CallLogItemRow(
                        log = log,
                        onDelete = { onDeleteLog(log) },
                        onDial = { onRedial(log.sipAddress, log.displayName) }
                    )
                }
            }
        }
    }
}

@Composable
fun CallLogItemRow(
    log: CallLogEntry,
    onDelete: () -> Unit,
    onDial: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()) }
    val timeString = remember(log.timestamp) { formatter.format(Date(log.timestamp)) }

    val iconValue = when (log.direction) {
        "INCOMING" -> Icons.AutoMirrored.Filled.CallReceived
        "OUTGOING" -> Icons.AutoMirrored.Filled.CallMade
        else -> Icons.Filled.Block // MISSED
    }

    val iconColor = when (log.direction) {
        "INCOMING" -> CryptGreen
        "OUTGOING" -> CryptCyan
        else -> WarningRed
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CryptCardSurface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDial)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(iconColor.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(iconValue, contentDescription = log.direction, tint = iconColor, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            log.displayName,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 15.sp
                        )
                        if (log.isSecure) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                Icons.Filled.Security,
                                contentDescription = "Active SRTP secure media",
                                tint = CryptGreen,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        log.sipAddress,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    if (log.securityDetails.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            log.securityDetails,
                            color = CryptCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (log.direction == "MISSED") "Missed" else formatDuration(log.duration),
                    fontSize = 13.sp,
                    color = if (log.direction == "MISSED") WarningRed else TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        timeString,
                        fontSize = 10.sp,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(16.dp)
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = "Remove log entry", tint = Color.DarkGray, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
    }
}

private fun formatDuration(duration: Long): String {
    if (duration == 0L) return "0s"
    val m = duration / 60
    val s = duration % 60
    return if (m > 0) "${m}m ${s}s" else "${s}s"
}
