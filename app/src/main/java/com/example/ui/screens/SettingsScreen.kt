package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.SecurityAuditLog
import com.example.data.entity.SipAccount
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SettingsScreen(
    currentAccounts: List<SipAccount>,
    onAddAccount: (SipAccount) -> Unit,
    onDeleteAccount: (SipAccount) -> Unit,
    onSetActiveAccount: (SipAccount) -> Unit,
    securityLogs: List<SecurityAuditLog>,
    onClearAuditLogs: () -> Unit,
    onDisconnectAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddAccountDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Core Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "SIP SIGNALING PROFILES",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 16.sp
                )
                Text(
                    "Configure secure endpoints & servers",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            IconButton(
                onClick = { showAddAccountDialog = true },
                modifier = Modifier
                    .background(CryptGreen, CircleShape)
                    .size(36.dp)
                    .testTag("add_account_button"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFF0F172A))
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add SIP Profile")
            }
        }

        // 2. Active Profiles List
        if (currentAccounts.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CryptCardSurface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No credentials saved. Tap + on top to add SIP servers.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (account in currentAccounts) {
                    SipAccountRowItem(
                        account = account,
                        onSelect = { onSetActiveAccount(account) },
                        onDelete = { onDeleteAccount(account) }
                    )
                }
            }
        }

        // Global Disconnect control
        Button(
            onClick = onDisconnectAll,
            colors = ButtonDefaults.buttonColors(containerColor = WarningRed.copy(alpha = 0.15f), contentColor = WarningRed),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("disconnect_all_profiles_button")
        ) {
            Icon(Icons.Default.PowerSettingsNew, contentDescription = "Hangup signaling sessions", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("TEAR DOWN ALL SIGNALLING CONNECTIONS", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 3. Cryptographic Handshake Terminal Auditor
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "CONNECTION AUDIT TERMINAL",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 16.sp
                )
                Text(
                    "Raw cryptographic handshakes details log",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            if (securityLogs.isNotEmpty()) {
                IconButton(onClick = onClearAuditLogs, modifier = Modifier.testTag("clear_audits_button")) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Clear logs console",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Beautiful Monospace Console Container for handshakes
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF04060B))
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            if (securityLogs.isEmpty()) {
                Text(
                    "> TERMINAL SECURE AUDITOR IDLE\n> A waiting incoming package handshakes...",
                    color = Color.DarkGray,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    modifier = Modifier.testTag("empty_logs_terminal_placeholder")
                )
            } else {
                val dateFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(securityLogs) { log ->
                        val colorText = when (log.severity) {
                            "SUCCESS" -> CryptGreen
                            "INFO" -> CryptCyan
                            "WARNING" -> AlertOrange
                            "ERROR" -> WarningRed
                            else -> Color.White
                        }
                        val prefix = when (log.eventType) {
                            "REGISTRATION" -> "[SIP-SIG]"
                            "HANDSHAKE" -> "[ZRTP-DH]"
                            "SAS_VERIFICATION" -> "[ID-AUTH]"
                            else -> "[SYS-OPS]"
                        }
                        Text(
                            text = "> ${dateFormat.format(Date(log.timestamp))} $prefix ${log.message}",
                            color = colorText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }

    if (showAddAccountDialog) {
        AddSipAccountDialog(
            onDismiss = { showAddAccountDialog = false },
            onConfirm = { account ->
                onAddAccount(account)
                showAddAccountDialog = false
            }
        )
    }
}

@Composable
fun SipAccountRowItem(
    account: SipAccount,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (account.isActive) CryptGreen.copy(alpha = 0.05f) else CryptCardSurface
        ),
        shape = RoundedCornerShape(14.dp),
        border = if (account.isActive) borderStroke(1.dp, CryptGreen) else null,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("account_item_${account.accountName.replace(" ", "_")}")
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
                        .size(38.dp)
                        .background(
                            if (account.isActive) CryptGreen.copy(alpha = 0.12f) else SlateGray.copy(alpha = 0.1f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (account.isActive) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                        contentDescription = "Active status descriptor",
                        tint = if (account.isActive) CryptGreen else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            account.accountName,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                        if (account.isActive) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "ACTIVE",
                                fontFamily = FontFamily.Monospace,
                                color = CryptGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(CryptGreen.copy(alpha = 0.15f), RoundedCornerShape(3.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "${account.username}@${account.domain}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        "Proxy: ${account.outboundProxy.ifBlank { "None" }} | Protocol: ${account.transport} | Security: " +
                                if (account.srtpEnabled) "SRTP-AES256" else "None",
                        fontSize = 10.sp,
                        color = CryptCyan,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Delete SIP profile credentials",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AddSipAccountDialog(
    onDismiss: () -> Unit,
    onConfirm: (SipAccount) -> Unit
) {
    var accountName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var domain by remember { mutableStateOf("") }
    var outboundProxy by remember { mutableStateOf("ast.cdoapp.online:5066") }
    var transport by remember { mutableStateOf("TLS (Secure)") }
    var srtpEnabled by remember { mutableStateOf(true) }
    var zrtpEnabled by remember { mutableStateOf(true) }

    var errors by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "NEW CREDENTIAL DESCRIPTOR",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = CryptCyan
            )
        },
        containerColor = CryptCardSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextPrimary,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = accountName,
                    onValueChange = { accountName = it },
                    label = { Text("Profile Name (e.g. secure trunk)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = CryptCyan,
                        focusedBorderColor = CryptCyan,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = BorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_account_name")
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("SIP Username") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = CryptCyan,
                        focusedBorderColor = CryptCyan,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = BorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_username")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("SIP authentication password") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = CryptCyan,
                        focusedBorderColor = CryptCyan,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = BorderColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text("SIP Domain (host:port)") },
                    placeholder = { Text("sip.securelink.net:5061") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = CryptCyan,
                        focusedBorderColor = CryptCyan,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = BorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_domain")
                )

                OutlinedTextField(
                    value = outboundProxy,
                    onValueChange = { outboundProxy = it },
                    label = { Text("Outbound Proxy (host:port)") },
                    placeholder = { Text("ast.cdoapp.online:5066") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = CryptCyan,
                        focusedBorderColor = CryptCyan,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = BorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_outbound_proxy")
                )

                // Transport Selection Dropdown Simulation via simple Row
                Text("Transport Protocol:", fontSize = 12.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val transportsList = listOf("TLS", "UDP", "TCP")
                    transportsList.forEach { item ->
                        val selected = transport.startsWith(item)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) CryptCyan.copy(alpha = 0.15f) else Color.Transparent)
                                .border(1.dp, if (selected) CryptCyan else BorderColor, RoundedCornerShape(8.dp))
                                .clickable { transport = if (item == "TLS") "TLS (Secure)" else item }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                item,
                                color = if (selected) CryptCyan else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Secure Voice SRTP Keys", fontSize = 13.sp)
                    Switch(
                        checked = srtpEnabled,
                        onCheckedChange = { srtpEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CryptGreen,
                            checkedTrackColor = CryptGreen.copy(alpha = 0.3f)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Cryptographic ZRTP Shuffling", fontSize = 13.sp)
                    Switch(
                        checked = zrtpEnabled,
                        onCheckedChange = { zrtpEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CryptGreen,
                            checkedTrackColor = CryptGreen.copy(alpha = 0.3f)
                        )
                    )
                }

                errors?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (accountName.isBlank() || username.isBlank() || domain.isBlank()) {
                        errors = "All fields except password are required"
                        return@Button
                    }
                    onConfirm(
                        SipAccount(
                            accountName = accountName,
                            username = username,
                            password = password,
                            domain = domain,
                            transport = transport,
                            outboundProxy = outboundProxy.ifBlank { "ast.cdoapp.online:5066" },
                            srtpEnabled = srtpEnabled,
                            zrtpEnabled = zrtpEnabled,
                            isActive = true // Auto activate newly created accounts
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CryptGreen, contentColor = Color(0xFF0F172A)),
                modifier = Modifier.testTag("dialog_account_confirm_button")
            ) {
                Text("SAVE & CONNECT")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)
            ) {
                Text("CANCEL")
            }
        }
    )
}

@Composable
fun borderStroke(width: androidx.compose.ui.unit.Dp, color: Color) = androidx.compose.foundation.BorderStroke(width, color)
