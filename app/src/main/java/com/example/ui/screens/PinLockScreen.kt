package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GeoBackground
import com.example.ui.theme.GeoCrimson
import com.example.ui.theme.GeoCrimsonContainer
import com.example.ui.theme.GeoEmerald
import com.example.ui.theme.GeoPrimary
import com.example.ui.theme.GeoPrimaryContainer
import com.example.ui.theme.GeoSurface
import com.example.ui.theme.GeoSurfaceVariant
import com.example.ui.theme.GeoTextPrimary
import com.example.ui.theme.GeoTextSecondary

@Composable
fun PinLockScreen(
    isSetupMode: Boolean,
    onVerifyPin: (String) -> Boolean,
    onSetupPin: (String) -> Unit,
    onOpenDecoyCalculator: () -> Unit
) {
    var enteredPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var setupStep by remember { mutableStateOf(1) } // 1: Enter new PIN, 2: Confirm PIN
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun handleDigit(digit: String) {
        if (enteredPin.length < 6) {
            enteredPin += digit
            errorMessage = null

            if (enteredPin.length == 4 || enteredPin.length == 6) {
                if (isSetupMode) {
                    if (setupStep == 1) {
                        confirmPin = enteredPin
                        enteredPin = ""
                        setupStep = 2
                    } else if (setupStep == 2) {
                        if (enteredPin == confirmPin) {
                            onSetupPin(enteredPin)
                        } else {
                            errorMessage = "PINs do not match. Try again."
                            enteredPin = ""
                            setupStep = 1
                        }
                    }
                } else {
                    val valid = onVerifyPin(enteredPin)
                    if (!valid) {
                        errorMessage = "Incorrect PIN code"
                        enteredPin = ""
                    }
                }
            }
        }
    }

    fun handleBackspace() {
        if (enteredPin.isNotEmpty()) {
            enteredPin = enteredPin.dropLast(1)
            errorMessage = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Shield Header Icon
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = CircleShape,
                color = GeoPrimaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isSetupMode) Icons.Default.Security else Icons.Default.Lock,
                        contentDescription = null,
                        tint = GeoPrimary,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isSetupMode) {
                    if (setupStep == 1) "Create Security PIN" else "Confirm Security PIN"
                } else "SafeHer App Lock",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = GeoTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isSetupMode) {
                    "This app-specific PIN protects your location history & trusted contacts."
                } else "Enter your app PIN code (not phone lock PIN)",
                style = MaterialTheme.typography.bodyMedium.copy(color = GeoTextSecondary),
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }

        // PIN Indicator Dots
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val targetLength = 4
                for (i in 0 until targetLength) {
                    val isFilled = i < enteredPin.length
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp)
                            .background(
                                color = if (isFilled) GeoPrimary else GeoSurfaceVariant,
                                shape = CircleShape
                            )
                    )
                }
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = GeoCrimson,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // Custom Number Pad
        val digits = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("DECOY", "0", "DEL")
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            digits.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { item ->
                        when (item) {
                            "DEL" -> {
                                IconButton(
                                    onClick = { handleBackspace() },
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Backspace,
                                        contentDescription = "Delete",
                                        tint = GeoTextPrimary
                                    )
                                }
                            }
                            "DECOY" -> {
                                IconButton(
                                    onClick = onOpenDecoyCalculator,
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Calculate,
                                        contentDescription = "Decoy Calculator",
                                        tint = GeoPrimary
                                    )
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { handleDigit(item) },
                                    modifier = Modifier.size(72.dp),
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = GeoSurfaceVariant)
                                ) {
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            color = GeoTextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Footer Button
        if (!isSetupMode) {
            TextButton(onClick = onOpenDecoyCalculator) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = null,
                    tint = GeoPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Discreet Decoy Calculator Mode",
                    style = MaterialTheme.typography.labelLarge.copy(color = GeoPrimary, fontWeight = FontWeight.Bold)
                )
            }
        } else {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

