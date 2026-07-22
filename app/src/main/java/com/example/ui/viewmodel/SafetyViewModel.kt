package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.entity.EmergencyAlert
import com.example.data.entity.EmergencyContact
import com.example.data.entity.LocationLog
import com.example.data.preferences.SecurityPreferences
import com.example.repository.SafetyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class AppScreen {
    PIN_LOCK,
    PIN_SETUP,
    DASHBOARD,
    HISTORY,
    CONTACTS,
    SAFETY_TOOLS,
    DECOY_CALCULATOR,
    FAKE_CALL
}

data class FakeCallInfo(
    val callerName: String = "Mom",
    val callerNumber: String = "+1 (555) 019-2831",
    val delaySeconds: Int = 5,
    val isRinging: Boolean = false,
    val isConnected: Boolean = false
)

data class SafetyUiState(
    val isAppUnlocked: Boolean = false,
    val isPinConfigured: Boolean = false,
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val activeAlert: EmergencyAlert? = null,
    val contacts: List<EmergencyContact> = emptyList(),
    val locationLogs: List<LocationLog> = emptyList(),
    val currentLatitude: Double = 37.7749,
    val currentLongitude: Double = -122.4194,
    val currentAddress: String = "Market St & 4th St, San Francisco, CA",
    val currentBattery: Int = 88,
    val sosCountdown: Int? = null,
    val toastMessage: String? = null,
    val fakeCallInfo: FakeCallInfo? = null,
    val stealthSosMode: Boolean = true,
    val selectedHistorySessionId: String? = null
)

class SafetyViewModel(application: Application) : AndroidViewModel(application) {
    val repository = SafetyRepository(application)
    private val securityPrefs = repository.securityPrefs

    private val _uiState = MutableStateFlow(SafetyUiState())
    val uiState: StateFlow<SafetyUiState> = _uiState.asStateFlow()

    private var gpsUpdateJob: Job? = null
    private var sosCountdownJob: Job? = null
    private var fakeCallJob: Job? = null

    init {
        val pinSet = securityPrefs.isPinSet
        val initialScreen = if (pinSet) AppScreen.PIN_LOCK else AppScreen.PIN_SETUP
        _uiState.value = _uiState.value.copy(
            isPinConfigured = pinSet,
            isAppUnlocked = !pinSet,
            currentScreen = if (!pinSet) AppScreen.PIN_SETUP else AppScreen.PIN_LOCK,
            stealthSosMode = securityPrefs.stealthSosEnabled
        )

        viewModelScope.launch {
            repository.allContacts.collectLatest { contacts ->
                _uiState.value = _uiState.value.copy(contacts = contacts)
            }
        }

        viewModelScope.launch {
            repository.activeAlert.collectLatest { alert ->
                _uiState.value = _uiState.value.copy(activeAlert = alert)
                if (alert != null && alert.status == "ACTIVE") {
                    startGpsStreamSimulation(alert.sessionId)
                } else {
                    gpsUpdateJob?.cancel()
                }
            }
        }

        viewModelScope.launch {
            repository.recentLocationLogs.collectLatest { logs ->
                _uiState.value = _uiState.value.copy(locationLogs = logs)
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        // Require unlock unless going to lock or setup screen
        if (!uiState.value.isAppUnlocked && screen != AppScreen.PIN_LOCK && screen != AppScreen.PIN_SETUP) {
            _uiState.value = _uiState.value.copy(currentScreen = AppScreen.PIN_LOCK)
            return
        }
        _uiState.value = _uiState.value.copy(currentScreen = screen)
    }

    fun setupNewPin(pin: String) {
        if (pin.length < 4) {
            showToast("PIN must be at least 4 digits")
            return
        }
        securityPrefs.setPin(pin)
        // Also set a default duress PIN if desired
        securityPrefs.setDuressPin("9999")
        _uiState.value = _uiState.value.copy(
            isPinConfigured = true,
            isAppUnlocked = true,
            currentScreen = AppScreen.DASHBOARD
        )
        showToast("App PIN configured successfully!")
    }

    fun verifyPin(pin: String): Boolean {
        val result = securityPrefs.checkPin(pin)
        return when (result) {
            SecurityPreferences.PinCheckResult.VALID -> {
                _uiState.value = _uiState.value.copy(
                    isAppUnlocked = true,
                    currentScreen = AppScreen.DASHBOARD
                )
                showToast("Unlocked")
                true
            }
            SecurityPreferences.PinCheckResult.DURESS_TRIGGERED -> {
                // Duress PIN entered! Secretly trigger emergency SOS and enter decoy screen
                _uiState.value = _uiState.value.copy(
                    isAppUnlocked = true,
                    currentScreen = AppScreen.DASHBOARD
                )
                triggerSosNow("DURESS_PIN", silent = true)
                showToast("Unlocked")
                true
            }
            SecurityPreferences.PinCheckResult.INVALID -> {
                showToast("Incorrect PIN")
                vibrate(200)
                false
            }
            SecurityPreferences.PinCheckResult.NOT_SET -> {
                _uiState.value = _uiState.value.copy(currentScreen = AppScreen.PIN_SETUP)
                false
            }
        }
    }

    fun lockApp() {
        if (securityPrefs.isPinSet) {
            _uiState.value = _uiState.value.copy(
                isAppUnlocked = false,
                currentScreen = AppScreen.PIN_LOCK
            )
        }
    }

    fun startSosCountdown(method: String = "ONE_TAP_SOS") {
        vibrate(300)
        sosCountdownJob?.cancel()
        val seconds = securityPrefs.countdownSeconds
        _uiState.value = _uiState.value.copy(sosCountdown = seconds)

        sosCountdownJob = viewModelScope.launch {
            for (i in seconds downTo 1) {
                _uiState.value = _uiState.value.copy(sosCountdown = i)
                vibrate(100)
                delay(1000)
            }
            _uiState.value = _uiState.value.copy(sosCountdown = null)
            triggerSosNow(method, silent = uiState.value.stealthSosMode)
        }
    }

    fun cancelSosCountdown() {
        sosCountdownJob?.cancel()
        sosCountdownJob = null
        _uiState.value = _uiState.value.copy(sosCountdown = null)
        showToast("SOS alert countdown cancelled")
    }

    fun triggerSosNow(method: String = "ONE_TAP_SOS", silent: Boolean = true) {
        viewModelScope.launch {
            vibrate(600)
            val sessionId = repository.triggerEmergencyAlert(
                triggerMethod = method,
                initialLat = uiState.value.currentLatitude,
                initialLng = uiState.value.currentLongitude,
                isSilent = silent
            )
            showToast("Emergency SOS Alert Active! Live tracking enabled.")
        }
    }

    fun resolveCurrentAlert() {
        val active = uiState.value.activeAlert ?: return
        viewModelScope.launch {
            repository.resolveAlert(active.sessionId)
            showToast("Emergency alert resolved & marked safe.")
        }
    }

    fun setStealthSosMode(enabled: Boolean) {
        securityPrefs.stealthSosEnabled = enabled
        _uiState.value = _uiState.value.copy(stealthSosMode = enabled)
    }

    private fun startGpsStreamSimulation(sessionId: String) {
        gpsUpdateJob?.cancel()
        gpsUpdateJob = viewModelScope.launch {
            var lat = uiState.value.currentLatitude
            var lng = uiState.value.currentLongitude
            var step = 0

            val addresses = listOf(
                "Market St & 4th St, San Francisco, CA",
                "Mission St & 5th St, San Francisco, CA",
                "Powell St & Geary St, San Francisco, CA",
                "Union Square Transit Hub, San Francisco, CA"
            )

            while (true) {
                delay(4000) // update coordinates every 4s
                step++
                lat += (Math.random() - 0.48) * 0.0008
                lng += (Math.random() - 0.48) * 0.0008
                val currentAddress = addresses[step % addresses.size]

                _uiState.value = _uiState.value.copy(
                    currentLatitude = lat,
                    currentLongitude = lng,
                    currentAddress = currentAddress
                )

                repository.addLocationPoint(
                    sessionId = sessionId,
                    latitude = lat,
                    longitude = lng,
                    speed = (12.0f + (Math.random() * 8.0f).toFloat()),
                    address = currentAddress,
                    battery = (88 - (step / 5)).coerceAtLeast(10)
                )
            }
        }
    }

    // Contact Operations
    fun addContact(name: String, phone: String, relationship: String, isPrimary: Boolean) {
        viewModelScope.launch {
            repository.addContact(
                EmergencyContact(
                    name = name,
                    phoneNumber = phone,
                    relationship = relationship,
                    isPrimary = isPrimary,
                    sendSmsAlert = true,
                    autoCallOnSos = isPrimary
                )
            )
            showToast("Contact added successfully")
        }
    }

    fun deleteContact(contact: EmergencyContact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
            showToast("Contact removed")
        }
    }

    // Safety Tools & Fake Call
    fun scheduleFakeCall(delaySeconds: Int, callerName: String = "Mom") {
        fakeCallJob?.cancel()
        showToast("Fake call scheduled in $delaySeconds seconds")
        fakeCallJob = viewModelScope.launch {
            delay(delaySeconds * 1000L)
            _uiState.value = _uiState.value.copy(
                fakeCallInfo = FakeCallInfo(
                    callerName = callerName,
                    callerNumber = "+1 (555) 019-2831",
                    delaySeconds = delaySeconds,
                    isRinging = true,
                    isConnected = false
                ),
                currentScreen = AppScreen.FAKE_CALL
            )
            vibratePattern()
        }
    }

    fun answerFakeCall() {
        val current = uiState.value.fakeCallInfo ?: return
        _uiState.value = _uiState.value.copy(
            fakeCallInfo = current.copy(isRinging = false, isConnected = true)
        )
    }

    fun endFakeCall() {
        _uiState.value = _uiState.value.copy(
            fakeCallInfo = null,
            currentScreen = AppScreen.DASHBOARD
        )
    }

    fun sendEmergencySms(context: Context, contact: EmergencyContact) {
        val locationUrl = uiState.value.activeAlert?.liveTrackingUrl ?: "https://safeher.app/track/sos_emergency"
        val message = "EMERGENCY ALERT: I need help! My live GPS location: $locationUrl - Address: ${uiState.value.currentAddress}"
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${contact.phoneNumber}")
            putExtra("sms_body", message)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            showToast("SMS App missing. Copying message: $message")
        }
    }

    fun makeEmergencyCall(context: Context, phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            showToast("Calling $phoneNumber")
        }
    }

    fun setSelectedHistorySession(sessionId: String?) {
        _uiState.value = _uiState.value.copy(selectedHistorySessionId = sessionId)
    }

    fun showToast(message: String) {
        _uiState.value = _uiState.value.copy(toastMessage = message)
        viewModelScope.launch {
            delay(2500)
            if (_uiState.value.toastMessage == message) {
                _uiState.value = _uiState.value.copy(toastMessage = null)
            }
        }
    }

    private fun vibrate(ms: Long) {
        try {
            val context = getApplication<Application>().applicationContext
            val vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Exception) {}
    }

    private fun vibratePattern() {
        try {
            val context = getApplication<Application>().applicationContext
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (vibrator.hasVibrator()) {
                val timings = longArrayOf(0, 500, 200, 500, 200, 500)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
            }
        } catch (_: Exception) {}
    }
}
