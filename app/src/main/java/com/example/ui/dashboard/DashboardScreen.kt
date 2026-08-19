package com.example.ui.dashboard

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.DownhillSkiing
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsGolf
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityEntity
import com.example.data.model.AthleteProfileEntity
import com.example.data.model.HealthMetricsEntity
import com.example.data.model.SportType
import com.example.ui.theme.ApexAmber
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
fun DashboardScreen(
    athleteProfile: AthleteProfileEntity?,
    latestHealth: HealthMetricsEntity?,
    activities: List<ActivityEntity>,
    onStartSportActivity: (SportType) -> Unit,
    onSelectActivity: (ActivityEntity) -> Unit,
    onNavigateToMaps: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Greeting & Hero Card
        item {
            HeroStatusHeader(athleteProfile = athleteProfile, latestHealth = latestHealth)
        }

        // Quick GPS Activity Start Launcher Grid
        item {
            Text(
                text = "START LIVE GPS RECORDING",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            QuickSportLauncherGrid(onStartSportActivity = onStartSportActivity)
        }

        // Weekly Volume Bar Cards
        item {
            WeeklyVolumeSummaryCard(athleteProfile = athleteProfile, activities = activities)
        }

        // Readiness & Physiological Gauges
        item {
            PhysiologicalReadinessCard(latestHealth = latestHealth)
        }

        // Recent Activities Feed
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT ACTIVITIES (${activities.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    letterSpacing = 1.2.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (activities.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No recorded activities yet. Tap any sport above to launch real-time GPS telemetry!",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        } else {
            items(activities) { activity ->
                ActivityFeedCard(activity = activity, onClick = { onSelectActivity(activity) })
            }
        }
    }
}

@Composable
private fun HeroStatusHeader(
    athleteProfile: AthleteProfileEntity?,
    latestHealth: HealthMetricsEntity?
) {
    val profile = athleteProfile ?: AthleteProfileEntity()
    val health = latestHealth ?: HealthMetricsEntity(0, 480, 85, 100, 110, 270, 48, 62, 22, 88, 85, 64f, 52f, 12f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorderDark, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Box {
            // Background hero image with dark gradient
            Image(
                painter = painterResource(id = com.example.R.drawable.outdoor_map_banner_1787143319386),
                contentDescription = "Map Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(28.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, SurfaceDark.copy(alpha = 0.95f))
                        )
                    )
            )

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GARMIN APEX 2030",
                            style = MaterialTheme.typography.labelSmall,
                            color = ApexOrange,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "Good Morning, ${profile.name}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(ApexGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .border(1.dp, ApexGreen, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "TRAINING PRODUCTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ApexGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricHeroBadge(title = "ACUTE LOAD", value = "642", unit = "TRIMP", color = ApexCyan)
                    MetricHeroBadge(title = "RECOVERY", value = "${health.recoveryPct}%", unit = "READY", color = ApexGreen)
                    MetricHeroBadge(title = "VO2 MAX EST", value = "${profile.vo2Max}", unit = "ml/kg/min", color = ApexOrange)
                    MetricHeroBadge(title = "BODY BATTERY", value = "${health.bodyBatteryPct}%", unit = "DRAIN LOW", color = ApexAmber)
                }
            }
        }
    }
}

@Composable
private fun MetricHeroBadge(title: String, value: String, unit: String, color: Color) {
    Column {
        Text(text = title, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
        Text(text = unit, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
    }
}

@Composable
private fun QuickSportLauncherGrid(onStartSportActivity: (SportType) -> Unit) {
    val sports = listOf(
        Pair(SportType.RUN, Icons.Filled.DirectionsRun),
        Pair(SportType.CYCLE, Icons.Filled.DirectionsBike),
        Pair(SportType.SWIM, Icons.Filled.Pool),
        Pair(SportType.HIKE, Icons.Filled.Hiking),
        Pair(SportType.SKI, Icons.Filled.DownhillSkiing),
        Pair(SportType.GOLF, Icons.Filled.SportsGolf)
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(sports) { (sport, icon) ->
            Card(
                modifier = Modifier
                    .width(105.dp)
                    .clickable { onStartSportActivity(sport) }
                    .testTag("start_sport_${sport.name.lowercase()}"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(ApexOrange.copy(0.4f), CardBorderDark)))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(ApexOrange.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = sport.displayName, tint = ApexOrange)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = sport.displayName,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = "Start", tint = ApexGreen, modifier = Modifier.size(12.dp))
                        Text(text = "RECORD", style = MaterialTheme.typography.labelSmall, color = ApexGreen, fontSize = 8.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyVolumeSummaryCard(
    athleteProfile: AthleteProfileEntity?,
    activities: List<ActivityEntity>
) {
    val profile = athleteProfile ?: AthleteProfileEntity()

    val totalRunKm = activities.filter { it.sportType == "RUN" }.sumOf { it.distanceMeters.toDouble() } / 1000.0
    val totalCycleKm = activities.filter { it.sportType == "CYCLE" }.sumOf { it.distanceMeters.toDouble() } / 1000.0
    val totalWalkKm = activities.filter { it.sportType == "WALK" || it.sportType == "HIKE" }.sumOf { it.distanceMeters.toDouble() } / 1000.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "WEEKLY TARGET PROGRESS",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            VolumeProgressBar(
                sport = "RUNNING",
                currentKm = totalRunKm.toFloat(),
                targetKm = profile.weeklyRunTargetKm,
                color = ApexOrange
            )
            Spacer(modifier = Modifier.height(10.dp))

            VolumeProgressBar(
                sport = "CYCLING",
                currentKm = totalCycleKm.toFloat(),
                targetKm = profile.weeklyCycleTargetKm,
                color = ApexCyan
            )
            Spacer(modifier = Modifier.height(10.dp))

            VolumeProgressBar(
                sport = "WALK & HIKE",
                currentKm = totalWalkKm.toFloat(),
                targetKm = profile.weeklyWalkTargetKm,
                color = ApexGreen
            )
        }
    }
}

@Composable
private fun VolumeProgressBar(sport: String, currentKm: Float, targetKm: Float, color: Color) {
    val progress = if (targetKm > 0) (currentKm / targetKm).coerceIn(0f, 1f) else 0f
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = sport, style = MaterialTheme.typography.labelSmall, color = TextWhite, fontWeight = FontWeight.Bold)
            Text(
                text = String.format(Locale.US, "%.1f / %.1f KM", currentKm, targetKm),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = SurfaceHighlightDark
        )
    }
}

@Composable
private fun PhysiologicalReadinessCard(latestHealth: HealthMetricsEntity?) {
    val health = latestHealth ?: HealthMetricsEntity(0, 480, 88, 110, 120, 250, 47, 62, 18, 85, 82, 64f, 52f, 12f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "SLEEP & HRV STATUS", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                    text = "${health.sleepDurationMinutes / 60}h ${health.sleepDurationMinutes % 60}m Sleep • Score ${health.sleepQualityScore}/100",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Resting HR: ${health.restingHeartRate} BPM • HRV: ${health.hrvMs} ms (BALANCED)",
                    style = MaterialTheme.typography.bodySmall,
                    color = ApexGreen
                )
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(ApexGreen.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Filled.Favorite, contentDescription = "HRV", tint = ApexGreen)
            }
        }
    }
}

@Composable
private fun ActivityFeedCard(activity: ActivityEntity, onClick: () -> Unit) {
    val sport = SportType.fromString(activity.sportType)
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.US)
    val dateStr = dateFormat.format(Date(activity.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("activity_item_${activity.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(ApexOrange.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (sport) {
                                SportType.RUN -> Icons.Filled.DirectionsRun
                                SportType.CYCLE -> Icons.Filled.DirectionsBike
                                SportType.SWIM -> Icons.Filled.Pool
                                SportType.HIKE -> Icons.Filled.Hiking
                                else -> Icons.Filled.FitnessCenter
                            },
                            contentDescription = sport.displayName,
                            tint = ApexOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = activity.title, style = MaterialTheme.typography.titleSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }

                Box(
                    modifier = Modifier
                        .background(ApexCyan.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "TRIMP ${activity.trainingLoadScore.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ApexCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "DISTANCE", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    Text(
                        text = String.format(Locale.US, "%.2f KM", activity.distanceMeters / 1000f),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column {
                    Text(text = "TIME", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    val mins = activity.durationSeconds / 60
                    val secs = activity.durationSeconds % 60
                    Text(
                        text = String.format(Locale.US, "%02d:%02d", mins, secs),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column {
                    Text(text = "AVG PACE / SPD", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    val paceMins = (activity.avgPaceSecondsPerKm / 60).toInt()
                    val paceSecs = (activity.avgPaceSecondsPerKm % 60).toInt()
                    val displayStr = if (sport == SportType.CYCLE) {
                        String.format(Locale.US, "%.1f km/h", activity.avgSpeedKmh)
                    } else {
                        String.format(Locale.US, "%d:%02d /km", paceMins, paceSecs)
                    }
                    Text(text = displayStr, style = MaterialTheme.typography.titleMedium, color = ApexOrange, fontWeight = FontWeight.ExtraBold)
                }
                Column {
                    Text(text = "AVG HR", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                    Text(text = "${activity.avgHeartRate} BPM", style = MaterialTheme.typography.titleMedium, color = ApexRed, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}
