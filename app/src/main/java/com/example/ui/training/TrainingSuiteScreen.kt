package com.example.ui.training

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HealthMetricsEntity
import com.example.data.model.PersonalRecordEntity
import com.example.data.model.TrainingSessionEntity
import com.example.ui.theme.ApexAmber
import com.example.ui.theme.ApexCyan
import com.example.ui.theme.ApexGreen
import com.example.ui.theme.ApexOrange
import com.example.ui.theme.ApexRed
import com.example.ui.theme.CanvasDark
import com.example.ui.theme.CardBorderDark
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import java.util.Locale

@Composable
fun TrainingSuiteScreen(
    trainingSessions: List<TrainingSessionEntity>,
    healthHistory: List<HealthMetricsEntity>,
    personalRecords: List<PersonalRecordEntity>,
    onCompleteSession: (TrainingSessionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "TRAINING & PERFORMANCE ENGINE",
            style = MaterialTheme.typography.labelSmall,
            color = ApexOrange,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Longitudinal Analytics",
            style = MaterialTheme.typography.headlineSmall,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SurfaceDark,
            contentColor = ApexOrange
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("TRAINING LOAD", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("WEEKLY PLAN", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("PR TROPHIES", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> TrainingLoadAnalyticsView(healthHistory = healthHistory)
                1 -> WeeklyPlanCalendarView(sessions = trainingSessions, onCompleteSession = onCompleteSession)
                2 -> PersonalRecordsTrophyView(records = personalRecords)
            }
        }
    }
}

@Composable
private fun TrainingLoadAnalyticsView(healthHistory: List<HealthMetricsEntity>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "LONGITUDINAL TRAINING LOAD (ATL vs CTL)", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "ACUTE LOAD (FATIGUE)", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                            Text(text = "64 TRIMP", style = MaterialTheme.typography.titleMedium, color = ApexOrange, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(text = "CHRONIC LOAD (FITNESS)", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                            Text(text = "52 TRIMP", style = MaterialTheme.typography.titleMedium, color = ApexCyan, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(text = "READINESS (TSB)", style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
                            Text(text = "+12 (OPTIMAL)", style = MaterialTheme.typography.titleMedium, color = ApexGreen, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // ATL / CTL Canvas Graph
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(CanvasDark, RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            val pathAtl = Path().apply {
                                moveTo(0f, h * 0.7f)
                                lineTo(w * 0.2f, h * 0.6f)
                                lineTo(w * 0.4f, h * 0.3f)
                                lineTo(w * 0.6f, h * 0.5f)
                                lineTo(w * 0.8f, h * 0.2f)
                                lineTo(w, h * 0.35f)
                            }
                            drawPath(path = pathAtl, color = ApexOrange, style = Stroke(width = 3.dp.toPx()))

                            val pathCtl = Path().apply {
                                moveTo(0f, h * 0.8f)
                                lineTo(w * 0.3f, h * 0.72f)
                                lineTo(w * 0.6f, h * 0.65f)
                                lineTo(w, h * 0.55f)
                            }
                            drawPath(path = pathCtl, color = ApexCyan, style = Stroke(width = 3.dp.toPx()))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyPlanCalendarView(
    sessions: List<TrainingSessionEntity>,
    onCompleteSession: (TrainingSessionEntity) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(sessions) { session ->
            val isCompleted = session.status == "COMPLETED"
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("session_item_${session.id}"),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(if (isCompleted) ApexGreen.copy(0.2f) else ApexOrange.copy(0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = session.dayOfWeek, style = MaterialTheme.typography.labelSmall, color = if (isCompleted) ApexGreen else ApexOrange, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = session.workoutTitle, style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text(text = session.description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }

                    if (isCompleted) {
                        Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = "Done", tint = ApexGreen)
                    } else {
                        Button(
                            onClick = { onCompleteSession(session) },
                            modifier = Modifier.height(36.dp).testTag("btn_complete_session_${session.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = ApexOrange)
                        ) {
                            Text(text = "COMPLETE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalRecordsTrophyView(records: List<PersonalRecordEntity>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(records) { pr ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pr_item_${pr.recordKey}"),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(ApexAmber.copy(0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Filled.EmojiEvents, contentDescription = "Trophy", tint = ApexAmber)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = pr.title, style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                            Text(text = "Achieved on ${pr.dateAchieved}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }

                    Text(text = pr.valueDisplay, style = MaterialTheme.typography.titleMedium, color = ApexOrange, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
