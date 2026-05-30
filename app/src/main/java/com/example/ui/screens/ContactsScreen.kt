package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.SecureContact
import com.example.ui.theme.BorderColor
import com.example.ui.theme.CryptCardSurface
import com.example.ui.theme.CryptCyan
import com.example.ui.theme.CryptGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ContactsScreen(
    contacts: List<SecureContact>,
    onAddContact: (String, String, String, String, Boolean, Boolean) -> Unit,
    onDeleteContact: (SecureContact) -> Unit,
    onUpdateContact: (SecureContact) -> Unit,
    onDialContact: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = CryptGreen,
                contentColor = Color(0xFF0F172A),
                modifier = Modifier.testTag("add_contact_fab")
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = "Add Cryptographic Endpoint")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // General Title Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CryptCardSurface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(CryptGreen.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.EnhancedEncryption, contentDescription = "Secure records count", tint = CryptGreen)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            "SECURE KEY ARCHIVE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = CryptGreen
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "${contacts.size} Encrypted Endpoints Saved",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (contacts.isEmpty()) {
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
                            Icons.Filled.AccountBox,
                            contentDescription = "Empty contacts placeholder",
                            tint = Color.DarkGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Archive empty",
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.testTag("empty_contacts_placeholder")
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Tap + to save a secure SIP account descriptor",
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
                    items(contacts) { contact ->
                        ContactItemRow(
                            contact = contact,
                            onDial = { onDialContact(contact.sipAddress, contact.displayName) },
                            onDelete = { onDeleteContact(contact) },
                            onToggleFavorite = {
                                onUpdateContact(contact.copy(isFavorite = !contact.isFavorite))
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddContactDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, sip, phone, email, fav, srtp ->
                onAddContact(name, sip, phone, email, fav, srtp)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun ContactItemRow(
    contact: SecureContact,
    onDial: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CryptCardSurface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDial)
            .testTag("contact_item_${contact.displayName.replace(" ", "_")}")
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
                // Tactical Rounded Initial Avatar
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(CryptCyan.copy(alpha = 0.08f), CircleShape)
                        .border(1.dp, CryptCyan.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = contact.displayName.filter { it.isUpperCase() }.take(2)
                    Text(
                        initials.ifBlank { contact.displayName.take(1).uppercase() },
                        fontWeight = FontWeight.Bold,
                        color = CryptCyan,
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            contact.displayName,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 15.sp
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        if (contact.sasVerified) {
                            Icon(
                                Icons.Filled.VerifiedUser,
                                contentDescription = "ZRTP Handshake identity confirmed",
                                tint = CryptGreen,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        contact.sipAddress,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (contact.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = "Toggle speed dial favorite",
                        tint = if (contact.isFavorite) CryptGreen else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete contact endpoint",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Boolean, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var sipAddress by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var isFavorite by remember { mutableStateOf(false) }
    var isSrtpRequired by remember { mutableStateOf(true) }

    var errors by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "REGISTER ENDPOINT PROFILE",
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
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = CryptCyan,
                        focusedBorderColor = CryptCyan,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = BorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_contact_name_input")
                )

                OutlinedTextField(
                    value = sipAddress,
                    onValueChange = { sipAddress = it },
                    label = { Text("SIP Address (URI)") },
                    placeholder = { Text("sip:alex@secure.net") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = CryptCyan,
                        focusedBorderColor = CryptCyan,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = BorderColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_contact_sip_input")
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Optional Phone Number") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = CryptCyan,
                        focusedBorderColor = CryptCyan,
                        unfocusedLabelColor = Color.Gray,
                        unfocusedBorderColor = BorderColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Add to Quick Speed Dial", fontSize = 13.sp)
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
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
                    Text("Enforce SRTP Encryption", fontSize = 13.sp)
                    Switch(
                        checked = isSrtpRequired,
                        onCheckedChange = { isSrtpRequired = it },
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
                    if (name.isBlank() || sipAddress.isBlank()) {
                        errors = "Name and SIP fields cannot be empty"
                        return@Button
                    }
                    val normalizedSip = if (sipAddress.startsWith("sip:")) sipAddress else "sip:$sipAddress"
                    onConfirm(name, normalizedSip, phoneNumber, email, isFavorite, isSrtpRequired)
                },
                colors = ButtonDefaults.buttonColors(containerColor = CryptGreen, contentColor = Color(0xFF0F172A)),
                modifier = Modifier.testTag("dialog_contact_confirm_button")
            ) {
                Text("SAVE PROFILE")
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
