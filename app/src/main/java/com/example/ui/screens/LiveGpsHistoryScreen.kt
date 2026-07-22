package com.example.ui.screens

import android.content.Context
import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.LocationLog
import com.example.ui.components.GpsMapVisualizer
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiveGpsHistoryScreen(
    locationLogs: List<LocationLog>,
    onShowToast: (String) -> Unit
) {
    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm:ss", Locale.getDefault())

    fun exportReportForPolice() {
        if (locationLogs.isEmpty()) {
            onShowToast("No location logs available to export")
            return
        }

        val reportBuilder = StringBuilder()
        reportBuilder.append("=== SAFEHER EMERGENCY GPS LOCATION TRACE REPORT ===\n")
        reportBuilder.append("Generated On: ${dateFormat.format(Date())}\n")
        reportBuilder.append("Total Waypoints: ${locationLogs.size}\n\n")

        locationLogs.forEachIndexed { index, log ->
            reportBuilder.append("Waypoint #${index + 1}\n")
            reportBuilder.append("Time: ${dateFormat.format(Date(log.timestamp))}\n")
            reportBuilder.append("Coordinates: Latitude ${log.latitude}, Longitude ${log.longitude}\n")
            reportBuilder.append("Accuracy: ±${log.accuracyMeters}m | Speed: ${log.speedKmH} km/h | Battery: ${log.batteryPercentage}%\n")
            reportBuilder.append("Address: ${log.addressText}\n")
            reportBuilder.append("--------------------------------------------------\n")
        }

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_SUBJECT, "SafeHer Emergency Location Trace Report")
            putExtra(Intent.EXTRA_TEXT, reportBuilder.toString())
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Export GPS Report for Emergency Services")
        context.startActivity(shareIntent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoBackground)
            .padding(16.dp)
    ) {
        // Top Header Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "GPS Tracking History",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = GeoTextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Official breadcrumb trace for emergency services & police",
                    style = MaterialTheme.typography.bodySmall.copy(color = GeoTextSecondary)
                )
            }

            Surface(
                shape = CircleShape,
                color = GeoCrimsonContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.GpsFixed,
                        contentDescription = null,
                        tint = GeoCrimson
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Map Canvas Visualizer
        GpsMapVisualizer(
            logs = locationLogs,
            isLive = false
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Export Report Button
        Button(
            onClick = { exportReportForPolice() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = GeoCrimson),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = "Export Report",
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "EXPORT REPORT FOR EMERGENCY SERVICES",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "WAYPOINTS TIMELINE (${locationLogs.size})",
            style = MaterialTheme.typography.labelMedium.copy(
                color = GeoTextSecondary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (locationLogs.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = GeoTextSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No recorded emergency waypoints yet",
                            style = MaterialTheme.typography.bodyMedium.copy(color = GeoTextSecondary)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(locationLogs.reversed()) { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = GeoCrimson,
                                        modifier = Modifier.size(8.dp)
                                    ) {}
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = dateFormat.format(Date(log.timestamp)),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = GeoTextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Text(
                                    text = "Battery: ${log.batteryPercentage}%",
                                    style = MaterialTheme.typography.labelSmall.copy(color = GeoEmerald, fontWeight = FontWeight.Bold)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Lat: %.5f, Lng: %.5f (±${log.accuracyMeters.toInt()}m)".format(log.latitude, log.longitude),
                                style = MaterialTheme.typography.bodyMedium.copy(color = GeoPrimary, fontWeight = FontWeight.SemiBold)
                            )

                            if (log.addressText.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = log.addressText,
                                    style = MaterialTheme.typography.bodySmall.copy(color = GeoTextSecondary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

