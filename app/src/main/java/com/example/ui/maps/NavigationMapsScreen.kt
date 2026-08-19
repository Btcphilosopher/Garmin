package com.example.ui.maps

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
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
import androidx.compose.runtime.mutableStateOf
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
import com.example.data.model.MapType
import com.example.data.model.RouteEntity
import com.example.engine.NavigationEngine
import com.example.ui.theme.ApexCyan
import com.example.ui.theme.ApexGreen
import com.example.ui.theme.ApexOrange
import com.example.ui.theme.CanvasDark
import com.example.ui.theme.CardBorderDark
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import java.util.Locale

@Composable
fun NavigationMapsScreen(
    routes: List<RouteEntity>,
    onCreateRoute: (RouteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMapType by remember { mutableStateOf(MapType.OUTDOOR) }
    var activeRoute by remember { mutableStateOf(routes.firstOrNull()) }
    var simulatedProgressMeters by remember { mutableStateOf(3400f) }

    val activeNavInstruction = remember(simulatedProgressMeters, activeRoute) {
        val totalDist = activeRoute?.distanceMeters ?: 12400f
        NavigationEngine.getInstructionsForRoute(simulatedProgressMeters, totalDist)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "OUTDOOR VECTOR MAP & NAVIGATION", style = MaterialTheme.typography.labelSmall, color = ApexOrange, fontWeight = FontWeight.Bold)
                    Text(text = "Expedition Navigation", style = MaterialTheme.typography.headlineSmall, color = TextWhite, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Map Layer Selector Tabs
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "MAP LAYER ENGINE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MapType.values().forEach { mapType ->
                            val isSelected = mapType == selectedMapType
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (isSelected) ApexOrange else SurfaceDark, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (isSelected) ApexOrange else CardBorderDark, RoundedCornerShape(8.dp))
                                    .clickable { selectedMapType = mapType }
                                    .padding(vertical = 8.dp)
                                    .testTag("map_type_${mapType.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mapType.displayName.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) CanvasDark else TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live Navigation Turn Banner Overlay
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(ApexOrange, CardBorderDark)))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(ApexOrange.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Filled.TurnLeft, contentDescription = "Turn", tint = ApexOrange, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "NEXT WAYPOINT TURN (${activeNavInstruction.distanceToTurnMeters.toInt()}m)", style = MaterialTheme.typography.labelSmall, color = ApexOrange, fontWeight = FontWeight.Bold)
                        Text(text = activeNavInstruction.turn.description, style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text(text = "Route: ${activeRoute?.name ?: "Alpine Summit Ridge Loop"} • Elev: ${activeNavInstruction.elevationAtTurnMeters.toInt()}m", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
        }

        // Vector Map Canvas Display
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "LIVE VECTOR CONTOUR RENDER (${selectedMapType.displayName.uppercase()})", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .background(CanvasDark, RoundedCornerShape(12.dp))
                            .padding(8.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw topographic contour lines
                            for (i in 1..5) {
                                val radius = i * 40f
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.08f),
                                    radius = radius,
                                    center = Offset(w * 0.5f, h * 0.5f),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }

                            // Draw route path line
                            val path = Path().apply {
                                moveTo(w * 0.15f, h * 0.8f)
                                cubicTo(w * 0.35f, h * 0.2f, w * 0.65f, h * 0.9f, w * 0.85f, h * 0.2f)
                            }
                            drawPath(
                                path = path,
                                color = ApexOrange,
                                style = Stroke(width = 5.dp.toPx())
                            )

                            // Current Position Dot
                            drawCircle(
                                color = ApexCyan,
                                radius = 8.dp.toPx(),
                                center = Offset(w * 0.45f, h * 0.42f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .background(SurfaceDark.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                .padding( horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "OFF-ROUTE: 0m", style = MaterialTheme.typography.labelSmall, color = ApexGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Saved Courses / Routes Library
        item {
            Text(
                text = "SAVED COURSES & TRAILS (${routes.size})",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        items(routes) { route ->
            val isSelected = activeRoute?.id == route.id
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { activeRoute = route }
                    .testTag("route_card_${route.id}"),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = if (isSelected) CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(ApexOrange, ApexCyan))) else CardDefaults.outlinedCardBorder()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = route.name, style = MaterialTheme.typography.titleMedium, color = TextWhite, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format(Locale.US, "%.1f KM • ↑ %dm Ascent • %s", route.distanceMeters / 1000f, route.elevationGainMeters.toInt(), route.terrainType),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .background(ApexOrange.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "FOLLOWING", style = MaterialTheme.typography.labelSmall, color = ApexOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
