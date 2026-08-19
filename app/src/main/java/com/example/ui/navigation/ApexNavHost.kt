package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.ApexViewModel
import com.example.ui.analysis.PostActivityDetailScreen
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.devices.DevicesScreen
import com.example.ui.live.LiveActivityScreen
import com.example.ui.maps.NavigationMapsScreen
import com.example.ui.profile.ProfileSettingsScreen
import com.example.ui.theme.ApexCyan
import com.example.ui.theme.ApexOrange
import com.example.ui.theme.CanvasDark
import com.example.ui.theme.CardBorderDark
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.training.TrainingSuiteScreen

@Composable
fun ApexNavHost(
    viewModel: ApexViewModel,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ApexScreen.Dashboard.route

    val athleteProfile by viewModel.athleteProfile.collectAsState()
    val allActivities by viewModel.allActivities.collectAsState()
    val allRoutes by viewModel.allRoutes.collectAsState()
    val allSessions by viewModel.allTrainingSessions.collectAsState()
    val healthHistory by viewModel.healthMetricsHistory.collectAsState()
    val latestHealth by viewModel.latestHealthMetrics.collectAsState()
    val allDevices by viewModel.allDevices.collectAsState()
    val personalRecords by viewModel.personalRecords.collectAsState()

    val selectedActivity by viewModel.selectedActivity.collectAsState()
    val selectedTelemetry by viewModel.selectedActivityTelemetry.collectAsState()

    val liveState by viewModel.liveState.collectAsState()
    val liveTelemetry by viewModel.liveTelemetrySamples.collectAsState()

    val exportText by viewModel.exportDialogContent.collectAsState()
    val exportTitle by viewModel.exportFormatTitle.collectAsState()

    Scaffold(
        bottomBar = {
            ApexBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = { route -> navController.navigate(route) {
                    popUpTo(ApexScreen.Dashboard.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                } }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = navController,
                startDestination = ApexScreen.Dashboard.route
            ) {
                composable(ApexScreen.Dashboard.route) {
                    DashboardScreen(
                        athleteProfile = athleteProfile,
                        latestHealth = latestHealth,
                        activities = allActivities,
                        onStartSportActivity = { sport ->
                            viewModel.startLiveActivity(sport)
                            navController.navigate(ApexScreen.Live.route)
                        },
                        onSelectActivity = { act ->
                            viewModel.selectActivityForAnalysis(act)
                            navController.navigate("activity_detail")
                        },
                        onNavigateToMaps = { navController.navigate(ApexScreen.Maps.route) }
                    )
                }

                composable(ApexScreen.Live.route) {
                    LiveActivityScreen(
                        liveState = liveState,
                        telemetrySamples = liveTelemetry,
                        onTogglePause = { viewModel.togglePauseLiveActivity() },
                        onRecordLap = { viewModel.recordLap() },
                        onSaveActivity = {
                            viewModel.saveLiveActivity { activityId ->
                                navController.navigate(ApexScreen.Dashboard.route)
                            }
                        },
                        onCancelActivity = {
                            viewModel.cancelLiveActivity()
                            navController.navigate(ApexScreen.Dashboard.route)
                        },
                        onSelectSportToStart = { sport -> viewModel.startLiveActivity(sport) }
                    )
                }

                composable("activity_detail") {
                    PostActivityDetailScreen(
                        activity = selectedActivity,
                        telemetrySamples = selectedTelemetry,
                        onBack = { navController.popBackStack() },
                        onExport = { act, format -> viewModel.exportActivityData(act, format) }
                    )
                }

                composable(ApexScreen.Maps.route) {
                    NavigationMapsScreen(
                        routes = allRoutes,
                        onCreateRoute = { route -> }
                    )
                }

                composable(ApexScreen.Training.route) {
                    TrainingSuiteScreen(
                        trainingSessions = allSessions,
                        healthHistory = healthHistory,
                        personalRecords = personalRecords,
                        onCompleteSession = { session -> viewModel.completeWorkoutSession(session) }
                    )
                }

                composable(ApexScreen.Devices.route) {
                    DevicesScreen(devices = allDevices)
                }

                composable(ApexScreen.Profile.route) {
                    ProfileSettingsScreen(
                        athleteProfile = athleteProfile,
                        onSaveProfile = { updated -> viewModel.updateProfile(updated) }
                    )
                }
            }

            // Export Dialog Payload Viewer
            if (exportText != null) {
                Dialog(onDismissRequest = { viewModel.dismissExportDialog() }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.8f),
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = exportTitle, style = MaterialTheme.typography.titleMedium, color = ApexOrange, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { viewModel.dismissExportDialog() }) {
                                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = TextWhite)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .background(CanvasDark, RoundedCornerShape(8.dp))
                                    .border(1.dp, CardBorderDark, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = exportText ?: "",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = TextWhite
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { viewModel.dismissExportDialog() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = ApexOrange)
                            ) {
                                Text(text = "CLOSE EXPORT", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
