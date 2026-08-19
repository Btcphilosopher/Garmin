package com.example.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CompassCalibration
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ApexCyan
import com.example.ui.theme.ApexOrange
import com.example.ui.theme.CanvasDark
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

sealed class ApexScreen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    object Dashboard : ApexScreen("dashboard", "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard")
    object Live : ApexScreen("live", "Live HUD", Icons.Filled.DirectionsRun, Icons.Outlined.DirectionsRun, "nav_live")
    object Maps : ApexScreen("maps", "Map & Route", Icons.Filled.Map, Icons.Outlined.Map, "nav_maps")
    object Training : ApexScreen("training", "Training", Icons.Filled.Assessment, Icons.Outlined.Assessment, "nav_training")
    object Devices : ApexScreen("devices", "Sensors", Icons.Filled.Sensors, Icons.Outlined.Sensors, "nav_devices")
    object Profile : ApexScreen("profile", "Athlete", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun ApexBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        ApexScreen.Dashboard,
        ApexScreen.Live,
        ApexScreen.Maps,
        ApexScreen.Training,
        ApexScreen.Devices,
        ApexScreen.Profile
    )

    NavigationBar(
        modifier = modifier.windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = CanvasDark,
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.title,
                        tint = if (isSelected) ApexOrange else TextMuted
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) ApexOrange else TextMuted
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = ApexOrange.copy(alpha = 0.15f)
                ),
                modifier = Modifier.testTag(item.testTag)
            )
        }
    }
}
