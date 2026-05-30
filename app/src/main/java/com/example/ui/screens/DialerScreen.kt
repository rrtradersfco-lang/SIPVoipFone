package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.engine.SipRegistrationState
import com.example.data.entity.SecureContact
import com.example.ui.theme.CryptCardSurface
import com.example.ui.theme.CryptCyan
import com.example.ui.theme.CryptGreen
import com.example.ui.theme.WarningRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DialerScreen(
    registrationState: SipRegistrationState,
    onMakeCall: (String, String) -> Unit,
    favoriteContacts: List<SecureContact>,
    onTriggerIncomingCall: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var sipInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Connection Status Banner Card
        RegistrationBannerCard(registrationState)

        Spacer(modifier = Modifier.height(12.dp))

        // 2. SIP URI Address Feed Field
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextField(
                value = sipInput,
                onValueChange = { sipInput = it },
                placeholder = {
                    Text(
                        "sip:username@server.domain",
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                trailingIcon = {
                    if (sipInput.isNotEmpty()) {
                        IconButton(onClick = { sipInput = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Clear URI")
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CryptCardSurface,
                    unfocusedContainerColor = CryptCardSurface,
                    focusedIndicatorColor = CryptGreen,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sip_address_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Favorites quick-dial bar
            if (favoriteContacts.isNotEmpty()) {
                Text(
                    "QUICK SECURE SPEED DIAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(favoriteContacts) { contact ->
                        AssistChip(
                            onClick = { sipInput = contact.sipAddress },
                            label = { Text(contact.displayName, color = CryptGreen) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.VerifiedUser,
                                    contentDescription = "Secure speed dial",
                                    tint = CryptGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = CryptCardSurface
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Symmetric Tactical Keypad Dialer Model
        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val keyRows = listOf(
                listOf("1" to " ", "2" to "A B C", "3" to "D E F"),
                listOf("4" to "G H I", "5" to "J K L", "6" to "M N O"),
                listOf("7" to "P Q R S", "8" to "T U V", "9" to "W X Y Z"),
                listOf("*" to "", "0" to "+", "#" to "")
            )

            for (row in keyRows) {
                Row(
                    modifier = Modifier.fillMaxWidth(0.85f),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (key in row) {
                        KeypadButton(
                            digit = key.first,
                            letters = key.second,
                            onClick = {
                                if (key.first == "0" && sipInput.isEmpty()) {
                                    sipInput += "+"
                                } else {
                                    sipInput += key.first
                                }
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Call Initiator Row & Tester Simulators
        Row(
            modifier = Modifier.fillMaxWidth(0.85f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Quick simulator button to trigger mock incoming security challenge call
            IconButton(
                onClick = {
                    onTriggerIncomingCall("sip:alice@secure.voip", "Alice Vance (CISO)")
                },
                modifier = Modifier
                    .size(54.dp)
                    .background(CryptCardSurface, CircleShape)
                    .testTag("simulate_incoming_button"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = CryptCyan)
            ) {
                Icon(Icons.Filled.RingVolume, contentDescription = "Simulate inbound caller", tint = CryptCyan)
            }

            // Central secure launch green call button
            IconButton(
                onClick = {
                    val address = sipInput.trim().ifBlank { "sip:alice@secure.voip" }
                    onMakeCall(address, "")
                },
                modifier = Modifier
                    .size(68.dp)
                    .background(CryptGreen, CircleShape)
                    .testTag("dialer_call_button"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFF0F172A))
            ) {
                Icon(
                    Icons.Filled.Call,
                    contentDescription = "Place Secure VOIP Call",
                    modifier = Modifier.size(28.dp)
                )
            }

            // Clear single index button
            IconButton(
                onClick = {
                    if (sipInput.isNotEmpty()) {
                        sipInput = sipInput.substring(0, sipInput.length - 1)
                    }
                },
                modifier = Modifier
                    .size(54.dp)
                    .background(CryptCardSurface, CircleShape),
                colors = IconButtonDefaults.iconButtonColors(contentColor = TextPrimary)
            ) {
                Icon(Icons.Filled.Backspace, contentDescription = "Backspace digit")
            }
        }
    }
}

@Composable
fun RegistrationBannerCard(state: SipRegistrationState) {
    val activeColor = when (state) {
        is SipRegistrationState.Registered -> CryptGreen
        is SipRegistrationState.Registering -> CryptCyan
        is SipRegistrationState.Failed -> WarningRed
        is SipRegistrationState.Unregistered -> Color.Gray
    }

    val activeText = when (state) {
        is SipRegistrationState.Registered -> "Registered & Secured"
        is SipRegistrationState.Registering -> "Connecting TLS Signatures..."
        is SipRegistrationState.Failed -> "Connection Failed"
        is SipRegistrationState.Unregistered -> "SIP Disconnected / Tap Settings"
    }

    val activeIcon = when (state) {
        is SipRegistrationState.Registered -> Icons.Default.Security
        is SipRegistrationState.Registering -> Icons.Default.Sync
        is SipRegistrationState.Failed -> Icons.Default.ErrorOutline
        is SipRegistrationState.Unregistered -> Icons.Default.LockOpen
    }

    val securityDesc = when (state) {
        is SipRegistrationState.Registered -> "Active Tunnel: ${state.server} as host ${state.username}."
        is SipRegistrationState.Registering -> "Validating server certificates..."
        is SipRegistrationState.Failed -> "Error: check credential logs in system settings."
        is SipRegistrationState.Unregistered -> "Communications are offline. Register profile."
    }

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = CryptCardSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(activeColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    activeIcon,
                    contentDescription = activeText,
                    tint = activeColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = activeText.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = activeColor,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(activeColor, CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = securityDesc,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun KeypadButton(
    digit: String,
    letters: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(68.dp)
            .clip(CircleShape)
            .background(CryptCardSurface)
            .clickable(onClick = onClick)
            .testTag("keypad_$digit"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = digit,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            if (letters.isNotEmpty()) {
                Text(
                    text = letters,
                    fontSize = 9.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
