package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.LocationLog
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
fun GpsMapVisualizer(
    logs: List<LocationLog>,
    modifier: Modifier = Modifier,
    isLive: Boolean = false
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = GeoSurfaceVariant),
        border = androidx.compose.foundation.BorderStroke(1.dp, GeoBorderLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.GpsFixed,
                    contentDescription = "GPS Status",
                    tint = if (isLive) GeoCrimson else GeoPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLive) "LIVE EMERGENCY GPS STREAM" else "RECORDED ROUTE TRACE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (isLive) GeoCrimson else GeoTextPrimary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = CircleShape,
                    color = if (isLive) GeoCrimsonContainer else GeoPrimaryContainer
                ) {
                    Text(
                        text = "${logs.size} Waypoints",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isLive) GeoCrimson else GeoOnPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Canvas Map Route Visualizer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color(0xFF1B1B1F), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (logs.isEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Awaiting GPS Signal...",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                        )
                    }
                } else {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Draw Grid Lines (Map Grid Simulation)
                        val gridCols = 6
                        val gridRows = 4
                        for (i in 1 until gridCols) {
                            val x = w * (i.toFloat() / gridCols)
                            drawLine(
                                color = Color.White.copy(alpha = 0.08f),
                                start = Offset(x, 0f),
                                end = Offset(x, h),
                                strokeWidth = 1f
                            )
                        }
                        for (j in 1 until gridRows) {
                            val y = h * (j.toFloat() / gridRows)
                            drawLine(
                                color = Color.White.copy(alpha = 0.08f),
                                start = Offset(0f, y),
                                end = Offset(w, y),
                                strokeWidth = 1f
                            )
                        }

                        // Normalize Lat / Lng to Canvas points
                        val minLat = logs.minOf { it.latitude }
                        val maxLat = logs.maxOf { it.latitude }
                        val minLng = logs.minOf { it.longitude }
                        val maxLng = logs.maxOf { it.longitude }

                        val latRange = (maxLat - minLat).coerceAtLeast(0.0001)
                        val lngRange = (maxLng - minLng).coerceAtLeast(0.0001)

                        val points = logs.map { log ->
                            val nx = ((log.longitude - minLng) / lngRange).toFloat()
                            val ny = 1.0f - ((log.latitude - minLat) / latRange).toFloat()
                            val cx = 24.dp.toPx() + nx * (w - 48.dp.toPx())
                            val cy = 24.dp.toPx() + ny * (h - 48.dp.toPx())
                            Offset(cx, cy)
                        }

                        // Draw Route Trail Line
                        if (points.size > 1) {
                            val path = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (p in points.drop(1)) {
                                    lineTo(p.x, p.y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = GeoCrimson,
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        // Draw Breadcrumb Waypoints
                        for (p in points) {
                            drawCircle(
                                color = GeoPrimary,
                                radius = 4.dp.toPx(),
                                center = p
                            )
                        }

                        // Start Marker (Green)
                        if (points.isNotEmpty()) {
                            drawCircle(
                                color = GeoEmerald,
                                radius = 8.dp.toPx(),
                                center = points.first()
                            )
                        }

                        // Current / Last Position Marker (Pulse Circle)
                        if (points.isNotEmpty()) {
                            val lastP = points.last()
                            drawCircle(
                                color = GeoCrimson.copy(alpha = 0.35f),
                                radius = 16.dp.toPx(),
                                center = lastP
                            )
                            drawCircle(
                                color = GeoCrimson,
                                radius = 9.dp.toPx(),
                                center = lastP
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 4.dp.toPx(),
                                center = lastP
                            )
                        }
                    }

                    // Map Overlay Badge
                    val latest = logs.last()
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .background(Color(0xFF1B1B1F).copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = null,
                                tint = GeoEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Lat: %.4f, Lng: %.4f".format(latest.latitude, latest.longitude),
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                            )
                        }
                    }
                }
            }

            if (logs.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                val current = logs.last()
                Text(
                    text = "Current Address: ${current.addressText.ifEmpty { "San Francisco Metro Area" }}",
                    style = MaterialTheme.typography.bodySmall.copy(color = GeoTextPrimary, fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "Accuracy: ±${current.accuracyMeters.toInt()}m • Speed: ${current.speedKmH.toInt()} km/h • Battery: ${current.batteryPercentage}%",
                    style = MaterialTheme.typography.labelSmall.copy(color = GeoTextSecondary)
                )
            }
        }
    }
}

