package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneCallback
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GeoBackground
import com.example.ui.theme.GeoBorderLight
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
fun SafetyToolsScreen(
    onOpenDecoyCalculator: () -> Unit,
    onScheduleFakeCall: (Int) -> Unit,
    onCallNumber: (String) -> Unit,
    onLockApp: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoBackground)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Title Header
        Text(
            text = "Emergency Safety Tools",
            style = MaterialTheme.typography.headlineSmall.copy(
                color = GeoTextPrimary,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = "Discreet features for safety, excusing yourself, & quick hotlines",
            style = MaterialTheme.typography.bodySmall.copy(color = GeoTextSecondary)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Decoy Calculator Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenDecoyCalculator() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = GeoPrimaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "Decoy Calculator",
                            tint = GeoPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Discreet Decoy Calculator",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GeoTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "App looks like a real calculator. Type '9110=' to trigger silent SOS.",
                        style = MaterialTheme.typography.bodySmall.copy(color = GeoTextSecondary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fake Call Scheduler Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = GeoPrimaryContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PhoneCallback,
                                contentDescription = "Fake Call",
                                tint = GeoPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Fake Incoming Call Generator",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = GeoTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Schedule a realistic incoming call to safely leave uncomfortable situations.",
                            style = MaterialTheme.typography.bodySmall.copy(color = GeoTextSecondary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onScheduleFakeCall(5) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = GeoPrimaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("In 5s", style = MaterialTheme.typography.labelMedium.copy(color = GeoPrimary, fontWeight = FontWeight.Bold))
                    }
                    Button(
                        onClick = { onScheduleFakeCall(15) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = GeoPrimaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("In 15s", style = MaterialTheme.typography.labelMedium.copy(color = GeoPrimary, fontWeight = FontWeight.Bold))
                    }
                    Button(
                        onClick = { onScheduleFakeCall(30) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = GeoPrimaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("In 30s", style = MaterialTheme.typography.labelMedium.copy(color = GeoPrimary, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Emergency Helpline Directory
        Text(
            text = "EMERGENCY HOTLINES DIRECTORY",
            style = MaterialTheme.typography.labelMedium.copy(
                color = GeoTextSecondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
        )
        Spacer(modifier = Modifier.height(10.dp))

        val hotlines = listOf(
            Triple("National Emergency 911", "911", "Police / Ambulance / Fire"),
            Triple("Women Helpline Number", "1091", "24/7 Toll-Free Women Safety"),
            Triple("Domestic Violence Hotline", "1-800-799-7233", "Support & Crisis Intervention"),
            Triple("Crisis Text / Helpline", "988", "Suicide & Crisis Lifeline")
        )

        hotlines.forEach { (title, number, sub) ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = GeoTextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "$number • $sub",
                            style = MaterialTheme.typography.bodySmall.copy(color = GeoTextSecondary)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { onCallNumber(number) },
                        colors = ButtonDefaults.buttonColors(containerColor = GeoEmerald),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CALL", style = MaterialTheme.typography.labelMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Security Lock Button
        Button(
            onClick = onLockApp,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GeoCrimsonContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = GeoCrimson
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "LOCK SAFEHER APP NOW",
                style = MaterialTheme.typography.labelLarge.copy(color = GeoCrimson, fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

