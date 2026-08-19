package com.example.ui.live

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SportType
import com.example.data.model.TelemetrySampleEntity
import com.example.engine.LiveSimulationState
import com.example.ui.theme.ApexAmber
import com.example.ui.theme.ApexCyan
import com.example.ui.theme.ApexGreen
import com.example.ui.theme.ApexOrange
import com.example.ui.theme.ApexRed
import com.example.ui.theme.CanvasDark
import com.example.ui.theme.CardBorderDark
import com.example.ui.theme.HRZone1Color
import com.example.ui.theme.HRZone2Color
import com.example.ui.theme.HRZone3Color
import com.example.ui.theme.HRZone4Color
import com.example.ui.theme.HRZone5Color
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceHighlightDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import java.util.Locale

@Composable
fun LiveActivityScreen(
    liveState: LiveSimulationState?,
    telemetrySamples: List<TelemetrySampleEntity>,
    onTogglePause: () -> Unit,
    onRecordLap: () -> Unit,
    onSaveActivity: () -> Unit,
    onCancelActivity: () -> Unit,
    onSelectSportToStart: (SportType) -> Unit,
    modifier: Modifier = Modifier
) {
    if (liveState == null) {
        NoActiveSessionScreen(onSelectSportToStart = onSelectSportToStart, modifier = modifier)
        return
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(16.dp)
    ) {
        // High Contrast Top Telemetry Sensor Status Header
        LiveSensorHeader(liveState = liveState)

        Spacer(modifier = Modifier.height(12.dp))

        // Data Screen Tabs
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = SurfaceDark,
            contentColor = ApexOrange,
            divider = {}
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text("CORE HUD", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text("PROFILE & MAP", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTabIndex == 2,
                onClick = { selectedTabIndex = 2 },
                text = { Text("ZONES", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTabIndex) {
                0 -> TacticalHudGrid(liveState = liveState)
                1 -> LiveMapAndProfileCanvas(telemetrySamples = telemetrySamples, liveState = liveState)
                2 -> LiveHrAndPowerZoneView(liveState = liveState)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recording Control Buttons Bar
        LiveControlButtons(
            isPaused = liveState.isPaused,
            onTogglePause = onTogglePause,
            onRecordLap = onRecordLap,
            onSaveActivity = onSaveActivity,
            onCancelActivity = onCancelActivity
        )
    }
}

@Composable
private fun NoActiveSessionScreen(
    onSelectSportToStart: (SportType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(ApexOrange.copy(alpha = 0.15f), CircleShape)
                .border(2.dp, ApexOrange, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Filled.GpsFixed, contentDescription = "GPS Lock", tint = ApexOrange, modifier = Modifier.size(36.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "GARMIN APEX LIVE COMPUTER", style = MaterialTheme.typography.titleMedium, color = TextMuted)
        Text(text = "READY FOR DISPATCH", style = MaterialTheme.typography.headlineMedium, color = TextWhite, fontWeight = FontWeight.ExtraBold)

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = "Select an outdoor or indoor activity mode to lock GPS and start measuring telemetry in real-time:", style = MaterialTheme.typography.bodyMedium, color = TextMuted)

        Spacer(modifier = Modifier.height(24.dp))

        val sports = listOf(SportType.RUN, SportType.CYCLE, SportType.HIKE, SportType.SWIM, SportType.SKI)
        sports.forEach { sport ->
            Button(
                onClick = { onSelectSportToStart(sport) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(vertical = 4.dp)
                    .testTag("launch_live_${sport.name.lowercase()}"),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
                border = ButtonDefaults.outlinedButtonBorder().copy(brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(ApexOrange, CardBorderDark)))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "LAUNCH ${sport.displayName.uppercase()} RECORDING", color = TextWhite, fontWeight = FontWeight.Bold)
                    Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = "Launch", tint = ApexOrange)
                }
            }
        }
    }
}

@Composable
private fun LiveSensorHeader(liveState: LiveSimulationState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(if (liveState.isPaused) ApexAmber else ApexGreen, CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (liveState.isPaused) "PAUSED" else "${liveState.sportType.displayName.uppercase()} LIVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (liveState.isPaused) ApexAmber else ApexGreen,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Filled.GpsFixed, contentDescription = "GPS", tint = ApexGreen, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "3D LOCK", style = MaterialTheme.typography.labelSmall, color = TextWhite, fontSize = 9.sp)

                Spacer(modifier = Modifier.width(12.dp))
                Icon(imageVector = Icons.Filled.Sensors, contentDescription = "Sensors", tint = ApexCyan, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "HRM-PRO", style = MaterialTheme.typography.labelSmall, color = TextWhite, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun TacticalHudGrid(liveState: LiveSimulationState) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Big Distance Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = CardDefaults.outlinedCardBorder()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "TOTAL DISTANCE", style = MaterialTheme.typography.labelMedium, color = TextMuted, letterSpacing = 1.sp)
                val distKm = liveState.distanceMeters / 1000f
                Text(
                    text = String.format(Locale.US, "%.2f", distKm),
                    style = MaterialTheme.typography.displayMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.Black
                )
                Text(text = "KILOMETERS", style = MaterialTheme.typography.labelSmall, color = ApexOrange, fontWeight = FontWeight.Bold)
            }
        }

        // Two-column Split: Pace/Speed & Duration
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "PACE / SPEED", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    val paceMins = (liveState.currentPaceSecondsPerKm / 60).toInt()
                    val paceSecs = (liveState.currentPaceSecondsPerKm % 60).toInt()
                    val displayPace = String.format(Locale.US, "%d:%02d", paceMins, paceSecs)
                    Text(text = displayPace, style = MaterialTheme.typography.headlineMedium, color = ApexOrange, fontWeight = FontWeight.Bold)
                    Text(text = "/ KM (${String.format(Locale.US, "%.1f km/h", liveState.currentSpeedKmh)})", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = "ELAPSED TIME", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    val hours = liveState.durationSeconds / 3600
                    val mins = (liveState.durationSeconds % 3600) / 60
                    val secs = liveState.durationSeconds % 60
                    val displayTime = if (hours > 0) {
                        String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
                    } else {
                        String.format(Locale.US, "%02d:%02d", mins, secs)
                    }
                    Text(text = displayTime, style = MaterialTheme.typography.headlineMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text(text = "LAP ${liveState.lapCount}", style = MaterialTheme.typography.labelSmall, color = ApexCyan)
                }
            }
        }

        // Three-column Split: Heart Rate, Elevation, Power
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "HEART RATE", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    Text(text = "${liveState.currentHeartRate}", style = MaterialTheme.typography.titleLarge, color = ApexRed, fontWeight = FontWeight.Bold)
                    Text(text = "ZONE ${liveState.currentZoneNumber}", style = MaterialTheme.typography.labelSmall, color = HRZone3Color, fontWeight = FontWeight.Bold)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "TOTAL ASCENT", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    Text(text = "↑ ${liveState.totalAscentMeters.toInt()} M", style = MaterialTheme.typography.titleLarge, color = ApexGreen, fontWeight = FontWeight.Bold)
                    Text(text = "${String.format(Locale.US, "%.1f%% Grade", liveState.currentGradePct)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "POWER / CAD", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    Text(text = "${liveState.currentPowerWatts} W", style = MaterialTheme.typography.titleLarge, color = ApexCyan, fontWeight = FontWeight.Bold)
                    Text(text = "${liveState.currentCadenceRpm} RPM", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun LiveMapAndProfileCanvas(
    telemetrySamples: List<TelemetrySampleEntity>,
    liveState: LiveSimulationState
) {
    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "LIVE ELEVATION PROFILE & TRACK", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(text = "Altitude: ${liveState.currentAltitudeMeters.toInt()} m • Grade: ${String.format(Locale.US, "%.1f%%", liveState.currentGradePct)}", style = MaterialTheme.typography.bodySmall, color = TextWhite)

            Spacer(modifier = Modifier.height(12.dp))

            // Canvas Elevation Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(CanvasDark, RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (telemetrySamples.size < 2) return@Canvas
                    val width = size.width
                    val height = size.height

                    val minAlt = telemetrySamples.minOf { it.altitudeMeters }
                    val maxAlt = telemetrySamples.maxOf { it.altitudeMeters }.coerceAtLeast(minAlt + 10.0)
                    val altRange = maxAlt - minAlt

                    val path = Path()
                    telemetrySamples.forEachIndexed { i, sample ->
                        val x = (i.toFloat() / (telemetrySamples.size - 1)) * width
                        val y = height - (((sample.altitudeMeters - minAlt) / altRange).toFloat() * height)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }

                    drawPath(
                        path = path,
                        color = ApexOrange,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveHrAndPowerZoneView(liveState: LiveSimulationState) {
    Card(
        modifier = Modifier.fillMaxSize(),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "HEART RATE ZONE DISTRIBUTION", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))

            HrZoneRow("Zone 5 — Max Exertion (>176 BPM)", HRZone5Color, liveState.currentZoneNumber == 5)
            HrZoneRow("Zone 4 — Threshold (163–176 BPM)", HRZone4Color, liveState.currentZoneNumber == 4)
            HrZoneRow("Zone 3 — Tempo (149–162 BPM)", HRZone3Color, liveState.currentZoneNumber == 3)
            HrZoneRow("Zone 2 — Aerobic (131–148 BPM)", HRZone2Color, liveState.currentZoneNumber == 2)
            HrZoneRow("Zone 1 — Recovery (<130 BPM)", HRZone1Color, liveState.currentZoneNumber == 1)
        }
    }
}

@Composable
private fun HrZoneRow(title: String, color: Color, isActive: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(
                if (isActive) color.copy(alpha = 0.2f) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(12.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = title, style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal)
        }
        if (isActive) {
            Text(text = "ACTIVE", style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun LiveControlButtons(
    isPaused: Boolean,
    onTogglePause: () -> Unit,
    onRecordLap: () -> Unit,
    onSaveActivity: () -> Unit,
    onCancelActivity: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Pause / Resume Toggle
        Button(
            onClick = onTogglePause,
            modifier = Modifier.weight(1f).height(50.dp).testTag("btn_toggle_pause"),
            colors = ButtonDefaults.buttonColors(containerColor = if (isPaused) ApexGreen else ApexOrange)
        ) {
            Icon(imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause, contentDescription = "Toggle Pause")
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = if (isPaused) "RESUME" else "PAUSE", fontWeight = FontWeight.Bold)
        }

        // LAP Button
        Button(
            onClick = onRecordLap,
            modifier = Modifier.height(50.dp).testTag("btn_record_lap"),
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceHighlightDark)
        ) {
            Icon(imageVector = Icons.Filled.Flag, contentDescription = "Lap", tint = TextWhite)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "LAP", color = TextWhite, fontWeight = FontWeight.Bold)
        }

        // SAVE Activity
        Button(
            onClick = onSaveActivity,
            modifier = Modifier.height(50.dp).testTag("btn_save_activity"),
            colors = ButtonDefaults.buttonColors(containerColor = ApexGreen)
        ) {
            Icon(imageVector = Icons.Filled.Check, contentDescription = "Save")
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = "SAVE", fontWeight = FontWeight.Bold)
        }
    }
}
