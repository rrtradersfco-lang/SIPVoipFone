package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.data.engine.CallState
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.CryptCardSurface
import com.example.ui.theme.CryptCyan
import com.example.ui.theme.CryptGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.CallLogViewModel
import com.example.ui.viewmodel.ContactViewModel
import com.example.ui.viewmodel.SipViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainTerminalContent()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTerminalContent() {
    val context = LocalContext.current
    val app = context.applicationContext as MKSoftPhoneApplication
    val coroutineScope = rememberCoroutineScope()

    // 1. Instantiating our 3 ViewModels cleanly
    val sipViewModel: SipViewModel = viewModel(
        factory = SipViewModel.Factory(app.sipAccountRepository, app.voipEngine)
    )
    val contactViewModel: ContactViewModel = viewModel(
        factory = ContactViewModel.Factory(app.secureContactRepository)
    )
    val callLogViewModel: CallLogViewModel = viewModel(
        factory = CallLogViewModel.Factory(app.callLogRepository, app.securityAuditRepository)
    )

    // 2. Observing reactive flows with standard lifetime hooks
    val registrationState by sipViewModel.registrationState.collectAsStateWithLifecycle()
    val callState by sipViewModel.callState.collectAsStateWithLifecycle()
    val telemetry by sipViewModel.telemetry.collectAsStateWithLifecycle()

    val contacts by contactViewModel.allContacts.collectAsStateWithLifecycle()
    val favoriteContacts by contactViewModel.favoriteContacts.collectAsStateWithLifecycle()
    val callLogs by callLogViewModel.allCallLogs.collectAsStateWithLifecycle()
    val securityLogs by callLogViewModel.recentSecurityLogs.collectAsStateWithLifecycle()

    // 3. Audio Record runtime permission handler
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasAudioPermission = isGranted
            if (isGranted) {
                callLogViewModel.addManualAudit(
                    type = "SYSTEM",
                    msg = "Voice audio recording permission checked and accepted.",
                    level = "INFO"
                )
            } else {
                callLogViewModel.addManualAudit(
                    type = "SYSTEM",
                    msg = "Permission check: RECORD_AUDIO was denied. Call sounds are disabled.",
                    level = "WARNING"
                )
            }
        }
    )

    LaunchedEffect(Unit) {
        if (!hasAudioPermission) {
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // 4. Checking if there is an active calling screen takeover
    val isCallActive = callState !is CallState.Idle

    if (isCallActive) {
        // dominate screen with Active Call HUD
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ObsidianBackground
        ) {
            ActiveCallScreen(
                callState = callState,
                telemetry = telemetry,
                onAnswerCall = { sipViewModel.answerCall() },
                onRejectCall = { sipViewModel.rejectCall() },
                onHangUp = { sipViewModel.hangUp() },
                onVerifySas = {
                    sipViewModel.verifySas()
                    // Verify contact SAS in Database if they are registered in contacts
                    if (callState is CallState.Connected) {
                        val activeCall = callState as CallState.Connected
                        coroutineScope.launch {
                            val contact = app.secureContactRepository.getContactBySip(activeCall.sipAddress)
                            if (contact != null) {
                                contactViewModel.setSasVerified(contact.id, true)
                            }
                        }
                    }
                },
                onToggleMute = { sipViewModel.toggleMute() },
                onToggleSpeaker = { sipViewModel.toggleSpeaker() },
                onToggleHold = { sipViewModel.toggleHold() }
            )
        }
    } else {
        // Standard Tab navigation panel
        var selectedTab by remember { mutableIntStateOf(0) }
        val titles = listOf("Dialer", "History", "Archive", "Terminal")
        val icons = listOf(
            Icons.Filled.Dialpad,
            Icons.Default.History,
            Icons.Filled.LockPerson,
            Icons.Filled.Terminal
        )

        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Filled.VerifiedUser,
                                contentDescription = "Active shield",
                                tint = CryptGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "M-K SOFTPHONE",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp,
                                color = TextPrimary,
                                letterSpacing = 2.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = ObsidianBackground
                    ),
                    modifier = Modifier.testTag("app_bar")
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = ObsidianBackground,
                    tonalElevation = 8.dp,
                    windowInsets = WindowInsets.navigationBars,
                    modifier = Modifier.testTag("bottom_navigation_bar")
                ) {
                    titles.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            label = {
                                Text(
                                    title,
                                    fontSize = 11.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 0.5.sp
                                )
                            },
                            icon = {
                                Box {
                                    Icon(
                                        icons[index],
                                        contentDescription = title,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = CryptGreen,
                                indicatorColor = CryptGreen,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            },
            containerColor = ObsidianBackground
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                Crossfade(targetState = selectedTab, label = "tabScreenTransition") { tabIndex ->
                    when (tabIndex) {
                        0 -> {
                            DialerScreen(
                                registrationState = registrationState,
                                onMakeCall = { sip, name -> sipViewModel.makeCall(sip, name) },
                                favoriteContacts = favoriteContacts,
                                onTriggerIncomingCall = { sip, name ->
                                    sipViewModel.simulateIncoming(sip, name)
                                }
                            )
                        }

                        1 -> {
                            CallHistoryScreen(
                                callLogs = callLogs,
                                onClearLogs = { callLogViewModel.clearHistory() },
                                onDeleteLog = { log -> callLogViewModel.deleteLog(log) },
                                onRedial = { sip, name -> sipViewModel.makeCall(sip, name) }
                            )
                        }

                        2 -> {
                            ContactsScreen(
                                contacts = contacts,
                                onAddContact = { name, sip, phone, email, fav, srtp ->
                                    contactViewModel.addContact(name, sip, phone, email, fav, srtp)
                                    callLogViewModel.addManualAudit(
                                        type = "SYSTEM",
                                        msg = "Added secure contact description for $name",
                                        level = "SUCCESS"
                                    )
                                },
                                onDeleteContact = { contact ->
                                    contactViewModel.deleteContact(contact)
                                    callLogViewModel.addManualAudit(
                                        type = "SYSTEM",
                                        msg = "Deleted secure contact key for ${contact.displayName}",
                                        level = "WARNING"
                                    )
                                },
                                onUpdateContact = { contact ->
                                    contactViewModel.updateContact(contact)
                                },
                                onDialContact = { sip, name ->
                                    sipViewModel.makeCall(sip, name)
                                }
                            )
                        }

                        3 -> {
                            SettingsScreen(
                                currentAccounts = sipViewModel.allAccounts.value,
                                onAddAccount = { account ->
                                    sipViewModel.addSipAccount(account)
                                },
                                onDeleteAccount = { account ->
                                    sipViewModel.deleteSipAccount(account)
                                },
                                onSetActiveAccount = { account ->
                                    sipViewModel.registerAccount(account)
                                },
                                securityLogs = securityLogs,
                                onClearAuditLogs = { callLogViewModel.clearSecurityLogs() },
                                onDisconnectAll = { sipViewModel.disconnect() }
                            )
                        }
                    }
                }
            }
        }
    }
}
