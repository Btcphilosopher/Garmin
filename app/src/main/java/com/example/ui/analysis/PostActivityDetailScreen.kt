package com.example.ui.analysis

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityEntity
import com.example.data.model.SportType
import com.example.data.model.TelemetrySampleEntity
import com.example.ui.theme.ApexCyan
import com.example.ui.theme.ApexGreen
import com.example.ui.theme.ApexOrange
import com.example.ui.theme.ApexRed
import com.example.ui.theme.CanvasDark
import com.example.ui.theme.CardBorderDark
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceHighlightDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PostActivityDetailScreen(
    activity: ActivityEntity?,
    telemetrySamples: List<TelemetrySampleEntity>,
    onBack: () -> Unit,
    onExport: (ActivityEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activity == null) {
        Box(modifier = modifier.fillMaxSize().background(CanvasDark), contentAlignment = Alignment.Center) {
            Text(text = "No activity selected", color = TextMuted)
        }
        return
    }

    val sport = SportType.fromString(activity.sportType)
    val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy • HH:mm", Locale.US)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Navigation Back Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("btn_back_activity")) {
                    Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = TextWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = activity.title, style = MaterialTheme.typography.titleLarge, color = TextWhite, fontWeight = FontWeight.Bold)
                    Text(text = dateFormat.format(Date(activity.timestamp)), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }

        // Core Summary Grid Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "${sport.displayName.uppercase()} PERFORMANCE ANALYSIS", style = MaterialTheme.typography.labelSmall, color = ApexOrange, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .background(ApexCyan.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(text = "TRIMP ${activity.trainingLoadScore.toInt()}", style = MaterialTheme.typography.labelSmall, color = ApexCyan, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DetailStatItem("DISTANCE", String.format(Locale.US, "%.2f KM", activity.distanceMeters / 1000f), ApexOrange)
                        val mins = activity.durationSeconds / 60
                        val secs = activity.durationSeconds % 60
                        DetailStatItem("DURATION", String.format(Locale.US, "%02d:%02d", mins, secs), TextWhite)
                        val paceMins = (activity.avgPaceSecondsPerKm / 60).toInt()
                        val paceSecs = (activity.avgPaceSecondsPerKm % 60).toInt()
                        DetailStatItem("AVG PACE", String.format(Locale.US, "%d:%02d /km", paceMins, paceSecs), ApexCyan)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DetailStatItem("AVG / MAX HR", "${activity.avgHeartRate} / ${activity.maxHeartRate} BPM", ApexRed)
                        DetailStatItem("ELEVATION ASCENT", "↑ ${activity.totalAscentMeters.toInt()} m", ApexGreen)
                        DetailStatItem("CALORIES", "${activity.caloriesBurned} kcal", TextWhite)
                    }
                }
            }
        }

        // GPS Route Map Canvas & Elevation Profile
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "GPS ROUTE TRACK & ELEVATION PROFILE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(CanvasDark, RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (telemetrySamples.size < 2) return@Canvas
                            val width = size.width
                            val height = size.height

                            val minLat = telemetrySamples.minOf { it.latitude }
                            val maxLat = telemetrySamples.maxOf { it.latitude }.coerceAtLeast(minLat + 0.0001)
                            val minLng = telemetrySamples.minOf { it.longitude }
                            val maxLng = telemetrySamples.maxOf { it.longitude }.coerceAtLeast(minLng + 0.0001)

                            val path = Path()
                            telemetrySamples.forEachIndexed { i, s ->
                                val x = (((s.longitude - minLng) / (maxLng - minLng)).toFloat()) * width
                                val y = height - ((((s.latitude - minLat) / (maxLat - minLat)).toFloat()) * height)
                                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            }

                            drawPath(
                                path = path,
                                color = ApexOrange,
                                style = Stroke(width = 4.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        // Weather Stamp Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Filled.WbSunny, contentDescription = "Weather", tint = ApexOrange, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "ENVIRONMENTAL CONDITIONS", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(text = activity.weatherCondition, style = MaterialTheme.typography.bodyMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Export Data Buttons (GPX, TCX, CSV, JSON)
        item {
            Text(text = "EXPORT ACTIVITY DATA (OFFLINE PREVIEW)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExportButton("GPX", activity, onExport, Modifier.weight(1f).testTag("btn_export_gpx"))
                ExportButton("TCX", activity, onExport, Modifier.weight(1f).testTag("btn_export_tcx"))
                ExportButton("CSV", activity, onExport, Modifier.weight(1f).testTag("btn_export_csv"))
                ExportButton("JSON", activity, onExport, Modifier.weight(1f).testTag("btn_export_json"))
            }
        }
    }
}

@Composable
private fun DetailStatItem(label: String, value: String, color: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ExportButton(
    format: String,
    activity: ActivityEntity,
    onExport: (ActivityEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = { onExport(activity, format) },
        modifier = modifier.height(44.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark),
        border = ButtonDefaults.outlinedButtonBorder().copy(brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(ApexOrange, CardBorderDark)))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Filled.Download, contentDescription = format, tint = ApexOrange, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = format, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}
