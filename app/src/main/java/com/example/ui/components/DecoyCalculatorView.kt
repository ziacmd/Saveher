package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.example.ui.theme.GeoPrimary
import com.example.ui.theme.GeoSurface
import com.example.ui.theme.GeoSurfaceVariant
import com.example.ui.theme.GeoTextPrimary
import com.example.ui.theme.GeoTextSecondary

@Composable
fun DecoyCalculatorView(
    onTriggerSos: (String) -> Unit,
    onUnlockApp: () -> Unit,
    onBack: () -> Unit
) {
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }

    val buttons = listOf(
        listOf("C", "±", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "SOS", "=")
    )

    fun onKeyClick(key: String) {
        when (key) {
            "C" -> {
                display = "0"
                expression = ""
            }
            "SOS" -> {
                onTriggerSos("DECOY_CALCULATOR_BUTTON")
            }
            "=" -> {
                // Check if current display matches secret trigger "9110" or "911"
                if (display == "9110" || display == "911") {
                    onTriggerSos("DECOY_CALCULATOR_SECRET_CODE")
                    display = "SOS SENT!"
                } else if (display == "1234") {
                    // Unlock full app
                    onUnlockApp()
                } else {
                    display = try {
                        val num = display.toDoubleOrNull() ?: 0.0
                        (num * 1.05).toString().take(6)
                    } catch (e: Exception) {
                        "Error"
                    }
                }
            }
            else -> {
                if (display == "0" || display == "SOS SENT!" || display == "Error") {
                    display = key
                } else {
                    if (display.length < 10) display += key
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoBackground)
            .padding(16.dp)
    ) {
        // Top Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = GeoTextPrimary
                )
            }
            Text(
                text = "Calculator",
                style = MaterialTheme.typography.titleMedium.copy(color = GeoTextSecondary)
            )
            IconButton(onClick = onUnlockApp) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "App Lock",
                    tint = GeoTextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Display Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression,
                style = MaterialTheme.typography.bodyLarge.copy(color = GeoTextSecondary)
            )
            Text(
                text = display,
                style = MaterialTheme.typography.displayLarge.copy(
                    color = if (display == "SOS SENT!") GeoCrimson else GeoTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp
                )
            )
            Text(
                text = "Tip: Type 9110 & '=' to trigger silent SOS",
                style = MaterialTheme.typography.labelSmall.copy(color = GeoTextSecondary)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calculator Keypad
        buttons.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                row.forEach { label ->
                    val isOperator = label in listOf("÷", "×", "-", "+", "=")
                    val isAction = label in listOf("C", "±", "%")
                    val isSosBtn = label == "SOS"

                    val btnColor = when {
                        isSosBtn -> GeoCrimson
                        isOperator -> GeoPrimary
                        isAction -> Color(0xFF5C6B73)
                        else -> GeoSurfaceVariant
                    }

                    Button(
                        onClick = { onKeyClick(label) },
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = btnColor)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = if (isOperator || isSosBtn || isAction) Color.White else GeoTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (label == "SOS") 14.sp else 22.sp
                            )
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

