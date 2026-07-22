package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DecoyCalculatorView
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FakeCallScreen
import com.example.ui.screens.LiveGpsHistoryScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.SafetyToolsScreen
import com.example.ui.screens.TrustedContactsScreen
import com.example.ui.theme.GeoBackground
import com.example.ui.theme.GeoBorderLight
import com.example.ui.theme.GeoPrimary
import com.example.ui.theme.GeoPrimaryContainer
import com.example.ui.theme.GeoSurface
import com.example.ui.theme.GeoTextPrimary
import com.example.ui.theme.GeoTextSecondary
import com.example.ui.theme.SafeHerTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.SafetyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafeHerTheme {
                SafeHerMainApp()
            }
        }
    }
}

@Composable
fun SafeHerMainApp(viewModel: SafetyViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    when (uiState.currentScreen) {
        AppScreen.PIN_LOCK -> {
            PinLockScreen(
                isSetupMode = false,
                onVerifyPin = { viewModel.verifyPin(it) },
                onSetupPin = {},
                onOpenDecoyCalculator = { viewModel.navigateTo(AppScreen.DECOY_CALCULATOR) }
            )
        }
        AppScreen.PIN_SETUP -> {
            PinLockScreen(
                isSetupMode = true,
                onVerifyPin = { false },
                onSetupPin = { viewModel.setupNewPin(it) },
                onOpenDecoyCalculator = { viewModel.navigateTo(AppScreen.DECOY_CALCULATOR) }
            )
        }
        AppScreen.DECOY_CALCULATOR -> {
            DecoyCalculatorView(
                onTriggerSos = { viewModel.triggerSosNow(it, silent = true) },
                onUnlockApp = { viewModel.navigateTo(AppScreen.PIN_LOCK) },
                onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) }
            )
        }
        AppScreen.FAKE_CALL -> {
            val callInfo = uiState.fakeCallInfo
            FakeCallScreen(
                callerName = callInfo?.callerName ?: "Mom",
                callerNumber = callInfo?.callerNumber ?: "+1 (555) 019-2831",
                isConnected = callInfo?.isConnected == true,
                onAnswer = { viewModel.answerFakeCall() },
                onEndCall = { viewModel.endFakeCall() }
            )
        }
        else -> {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = GeoSurface,
                        contentColor = GeoTextPrimary,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = uiState.currentScreen == AppScreen.DASHBOARD,
                            onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                            icon = { Icon(Icons.Default.Shield, contentDescription = "Dashboard") },
                            label = { Text("Dashboard") },
                            modifier = Modifier.testTag("nav_dashboard"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GeoPrimary,
                                selectedTextColor = GeoPrimary,
                                indicatorColor = GeoPrimaryContainer,
                                unselectedIconColor = GeoTextSecondary,
                                unselectedTextColor = GeoTextSecondary
                            )
                        )
                        NavigationBarItem(
                            selected = uiState.currentScreen == AppScreen.HISTORY,
                            onClick = { viewModel.navigateTo(AppScreen.HISTORY) },
                            icon = { Icon(Icons.Default.GpsFixed, contentDescription = "GPS History") },
                            label = { Text("GPS History") },
                            modifier = Modifier.testTag("nav_history"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GeoPrimary,
                                selectedTextColor = GeoPrimary,
                                indicatorColor = GeoPrimaryContainer,
                                unselectedIconColor = GeoTextSecondary,
                                unselectedTextColor = GeoTextSecondary
                            )
                        )
                        NavigationBarItem(
                            selected = uiState.currentScreen == AppScreen.CONTACTS,
                            onClick = { viewModel.navigateTo(AppScreen.CONTACTS) },
                            icon = { Icon(Icons.Default.People, contentDescription = "Contacts") },
                            label = { Text("Contacts") },
                            modifier = Modifier.testTag("nav_contacts"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GeoPrimary,
                                selectedTextColor = GeoPrimary,
                                indicatorColor = GeoPrimaryContainer,
                                unselectedIconColor = GeoTextSecondary,
                                unselectedTextColor = GeoTextSecondary
                            )
                        )
                        NavigationBarItem(
                            selected = uiState.currentScreen == AppScreen.SAFETY_TOOLS,
                            onClick = { viewModel.navigateTo(AppScreen.SAFETY_TOOLS) },
                            icon = { Icon(Icons.Default.Build, contentDescription = "Safety Tools") },
                            label = { Text("Safety Tools") },
                            modifier = Modifier.testTag("nav_tools"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = GeoPrimary,
                                selectedTextColor = GeoPrimary,
                                indicatorColor = GeoPrimaryContainer,
                                unselectedIconColor = GeoTextSecondary,
                                unselectedTextColor = GeoTextSecondary
                            )
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(GeoBackground)
                ) {
                    when (uiState.currentScreen) {
                        AppScreen.DASHBOARD -> {
                            DashboardScreen(
                                userName = "Sarah",
                                isActiveEmergency = uiState.activeAlert != null && uiState.activeAlert?.status == "ACTIVE",
                                activeSessionId = uiState.activeAlert?.sessionId,
                                liveUrl = uiState.activeAlert?.liveTrackingUrl,
                                contacts = uiState.contacts,
                                logs = uiState.locationLogs,
                                sosCountdown = uiState.sosCountdown,
                                stealthMode = uiState.stealthSosMode,
                                onStartSos = { viewModel.startSosCountdown() },
                                onCancelCountdown = { viewModel.cancelSosCountdown() },
                                onResolveEmergency = { viewModel.resolveCurrentAlert() },
                                onToggleStealthMode = { viewModel.setStealthSosMode(it) },
                                onTriggerFakeCall = { viewModel.scheduleFakeCall(3) },
                                onLockApp = { viewModel.lockApp() },
                                onCallNumber = { viewModel.makeEmergencyCall(context, it) },
                                onSendSms = { viewModel.sendEmergencySms(context, it) }
                            )
                        }
                        AppScreen.HISTORY -> {
                            LiveGpsHistoryScreen(
                                locationLogs = uiState.locationLogs,
                                onShowToast = { viewModel.showToast(it) }
                            )
                        }
                        AppScreen.CONTACTS -> {
                            TrustedContactsScreen(
                                contacts = uiState.contacts,
                                onAddContact = { name, phone, rel, isPrimary ->
                                    viewModel.addContact(name, phone, rel, isPrimary)
                                },
                                onDeleteContact = { viewModel.deleteContact(it) },
                                onSendTestSms = { viewModel.sendEmergencySms(context, it) },
                                onCallContact = { viewModel.makeEmergencyCall(context, it) }
                            )
                        }
                        AppScreen.SAFETY_TOOLS -> {
                            SafetyToolsScreen(
                                onOpenDecoyCalculator = { viewModel.navigateTo(AppScreen.DECOY_CALCULATOR) },
                                onScheduleFakeCall = { viewModel.scheduleFakeCall(it) },
                                onCallNumber = { viewModel.makeEmergencyCall(context, it) },
                                onLockApp = { viewModel.lockApp() }
                            )
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

