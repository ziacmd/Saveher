package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneCallback
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.entity.EmergencyContact
import com.example.ui.components.GpsMapVisualizer
import com.example.ui.theme.GeoBackground
import com.example.ui.theme.GeoBorder
import com.example.ui.theme.GeoBorderLight
import com.example.ui.theme.GeoCrimson
import com.example.ui.theme.GeoCrimsonContainer
import com.example.ui.theme.GeoEmerald
import com.example.ui.theme.GeoOnPrimaryContainer
import com.example.ui.theme.GeoPrimary
import com.example.ui.theme.GeoPrimaryContainer
import com.example.ui.theme.GeoSurface
import com.example.ui.theme.GeoSurfaceVariant
import com.example.ui.theme.GeoTextPrimary
import com.example.ui.theme.GeoTextSecondary

@Composable
fun DashboardScreen(
    userName: String,
    isActiveEmergency: Boolean,
    activeSessionId: String?,
    liveUrl: String?,
    contacts: List<EmergencyContact>,
    logs: List<com.example.data.entity.LocationLog>,
    sosCountdown: Int?,
    stealthMode: Boolean,
    onStartSos: () -> Unit,
    onCancelCountdown: () -> Unit,
    onResolveEmergency: () -> Unit,
    onToggleStealthMode: (Boolean) -> Unit,
    onTriggerFakeCall: () -> Unit,
    onLockApp: () -> Unit,
    onCallNumber: (String) -> Unit,
    onSendSms: (EmergencyContact) -> Unit
) {
    val scrollState = rememberScrollState()

    // Pulse animation for SOS button
    val infiniteTransition = rememberInfiniteTransition(label = "sosPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sosScale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoBackground)
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {
        // Geometric Balance Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GeoPrimary,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Shield Status",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Guardian • $userName",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = GeoTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(GeoEmerald, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ACTIVE PROTECTION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = GeoTextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                }
            }

            // PIN Secured Pill Badge
            Surface(
                onClick = onLockApp,
                shape = CircleShape,
                color = GeoPrimaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "PIN Secured",
                        tint = GeoOnPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PIN Secured",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = GeoOnPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Hero Banner Art
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
            border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(105.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_shield),
                    contentDescription = "Hero Shield Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(GeoPrimary.copy(alpha = 0.85f), GeoPrimary.copy(alpha = 0.25f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.CenterStart)
                ) {
                    Text(
                        text = "Real-Time Emergency Protection",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = if (isActiveEmergency) "BROADCASTING LIVE GPS STREAM" else "Discreet 1-Tap SOS Ready",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (isActiveEmergency) GeoCrimsonContainer else GeoPrimaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SOS Active State or Geometric Balance Big SOS Button
        if (sosCountdown != null) {
            // Countdown State
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = GeoCrimson)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TRIGGERING SOS ALERT IN",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$sosCountdown",
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 64.sp
                        )
                    )
                    Text(
                        text = "Silent SMS & Live GPS trace will be dispatched to ${contacts.size} contacts",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onCancelCountdown,
                        colors = ButtonDefaults.buttonColors(containerColor = GeoTextPrimary),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CANCEL WITH PIN",
                            style = MaterialTheme.typography.labelLarge.copy(color = Color.White, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        } else if (isActiveEmergency) {
            // Active Emergency Status Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = GeoCrimsonContainer),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, GeoCrimson)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = GeoCrimson,
                                modifier = Modifier.size(12.dp)
                            ) {}
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ACTIVE SOS EMERGENCY SESSION",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = GeoCrimson,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                        Button(
                            onClick = onResolveEmergency,
                            colors = ButtonDefaults.buttonColors(containerColor = GeoEmerald),
                            modifier = Modifier.height(36.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("I AM SAFE", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Live Tracking Link: ${liveUrl ?: "https://safeher.app/track/$activeSessionId"}",
                        style = MaterialTheme.typography.bodySmall.copy(color = GeoTextPrimary)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Shared with ${contacts.size} trusted contacts in priority chain.",
                        style = MaterialTheme.typography.labelSmall.copy(color = GeoTextSecondary)
                    )
                }
            }
        } else {
            // Geometric Concentric Ring SOS Container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = GeoSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "DISCREET ONE-TAP EMERGENCY SOS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = GeoTextSecondary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Concentric Circles + Pulse Ring
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(200.dp)
                    ) {
                        // Outer subtle geometric circle
                        Box(
                            modifier = Modifier
                                .size(196.dp)
                                .border(1.dp, GeoCrimson.copy(alpha = 0.15f), CircleShape)
                        )
                        // Inner ring circle
                        Box(
                            modifier = Modifier
                                .size(164.dp)
                                .border(1.dp, GeoCrimson.copy(alpha = 0.25f), CircleShape)
                        )
                        // Animated Pulse background
                        Surface(
                            modifier = Modifier
                                .size(142.dp)
                                .scale(pulseScale),
                            shape = CircleShape,
                            color = GeoCrimsonContainer
                        ) {}

                        // Core SOS Button
                        Surface(
                            modifier = Modifier
                                .size(126.dp)
                                .clickable { onStartSos() },
                            shape = CircleShape,
                            color = GeoCrimson,
                            shadowElevation = 8.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = "SOS Trigger",
                                        tint = Color.White,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = "SOS",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 2.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Tap once to initiate emergency broadcast",
                        style = MaterialTheme.typography.bodySmall.copy(color = GeoTextSecondary)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stealth Mode Switch Container
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(GeoSurfaceVariant, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (stealthMode) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = GeoPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (stealthMode) "Silent Stealth Mode" else "Audible Siren Mode",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = GeoTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (stealthMode) "Triggers alert silently without screen flash" else "Loud distress sound + screen flash",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GeoTextSecondary)
                                )
                            }
                        }
                        Switch(
                            checked = stealthMode,
                            onCheckedChange = onToggleStealthMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = GeoCrimson,
                                uncheckedThumbColor = GeoTextSecondary,
                                uncheckedTrackColor = GeoBorderLight
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Live GPS Tracking Map / History Trace Component
        GpsMapVisualizer(
            logs = logs,
            isLive = isActiveEmergency
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Safety Actions Row
        Text(
            text = "QUICK SAFETY TOOLS",
            style = MaterialTheme.typography.labelMedium.copy(
                color = GeoTextSecondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Fake Call Button
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onTriggerFakeCall() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Fake Call",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = GeoTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Excuse yourself safely",
                        style = MaterialTheme.typography.labelSmall.copy(color = GeoTextSecondary)
                    )
                }
            }

            // Call Police 911
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCallNumber("911") },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = GeoCrimsonContainer,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call 911",
                                tint = GeoCrimson
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Call 911",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = GeoTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Emergency Services",
                        style = MaterialTheme.typography.labelSmall.copy(color = GeoTextSecondary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Trusted Contacts Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TRUSTED EMERGENCY CONTACTS",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = GeoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                )
            )
            Surface(
                shape = CircleShape,
                color = GeoPrimaryContainer
            ) {
                Text(
                    text = "${contacts.size} Active",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = GeoOnPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        contacts.forEach { contact ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = GeoPrimary,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = contact.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = contact.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = GeoTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                if (contact.isPrimary) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = GeoPrimaryContainer
                                    ) {
                                        Text(
                                            text = "PRIMARY",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = GeoOnPrimaryContainer,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${contact.relationship} • ${contact.phoneNumber}",
                                style = MaterialTheme.typography.bodySmall.copy(color = GeoTextSecondary)
                            )
                        }
                    }

                    Row {
                        IconButton(onClick = { onSendSms(contact) }) {
                            Icon(
                                imageVector = Icons.Default.Sms,
                                contentDescription = "SMS",
                                tint = GeoPrimary
                            )
                        }
                        IconButton(onClick = { onCallNumber(contact.phoneNumber) }) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = GeoEmerald
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

