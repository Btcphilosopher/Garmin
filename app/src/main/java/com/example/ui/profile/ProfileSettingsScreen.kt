package com.example.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AthleteProfileEntity
import com.example.ui.theme.ApexCyan
import com.example.ui.theme.ApexOrange
import com.example.ui.theme.CanvasDark
import com.example.ui.theme.CardBorderDark
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite

@Composable
fun ProfileSettingsScreen(
    athleteProfile: AthleteProfileEntity?,
    onSaveProfile: (AthleteProfileEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val current = athleteProfile ?: AthleteProfileEntity()

    var name by remember(current) { mutableStateOf(current.name) }
    var age by remember(current) { mutableStateOf(current.age.toString()) }
    var weight by remember(current) { mutableStateOf(current.weightKg.toString()) }
    var height by remember(current) { mutableStateOf(current.heightCm.toString()) }
    var maxHr by remember(current) { mutableStateOf(current.maxHeartRate.toString()) }
    var restHr by remember(current) { mutableStateOf(current.restingHeartRate.toString()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasDark)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(text = "ATHLETE PHYSIOLOGY & CONFIG", style = MaterialTheme.typography.labelSmall, color = ApexOrange, fontWeight = FontWeight.Bold)
                Text(text = "Profile & Heart Rate Zones", style = MaterialTheme.typography.headlineSmall, color = TextWhite, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "PHYSIOLOGICAL BIOMETRICS", style = MaterialTheme.typography.labelSmall, color = TextMuted)

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Athlete Name") },
                        modifier = Modifier.fillMaxWidth().testTag("input_athlete_name"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ApexOrange,
                            unfocusedBorderColor = CardBorderDark,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it },
                            label = { Text("Age") },
                            modifier = Modifier.weight(1f).testTag("input_athlete_age"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ApexOrange, unfocusedBorderColor = CardBorderDark, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite)
                        )
                        OutlinedTextField(
                            value = weight,
                            onValueChange = { weight = it },
                            label = { Text("Weight (kg)") },
                            modifier = Modifier.weight(1f).testTag("input_athlete_weight"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ApexOrange, unfocusedBorderColor = CardBorderDark, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = maxHr,
                            onValueChange = { maxHr = it },
                            label = { Text("Max HR (BPM)") },
                            modifier = Modifier.weight(1f).testTag("input_max_hr"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ApexOrange, unfocusedBorderColor = CardBorderDark, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite)
                        )
                        OutlinedTextField(
                            value = restHr,
                            onValueChange = { restHr = it },
                            label = { Text("Resting HR (BPM)") },
                            modifier = Modifier.weight(1f).testTag("input_rest_hr"),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ApexOrange, unfocusedBorderColor = CardBorderDark, focusedTextColor = TextWhite, unfocusedTextColor = TextWhite)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val updated = current.copy(
                                name = name,
                                age = age.toIntOrNull() ?: current.age,
                                weightKg = weight.toFloatOrNull() ?: current.weightKg,
                                maxHeartRate = maxHr.toIntOrNull() ?: current.maxHeartRate,
                                restingHeartRate = restHr.toIntOrNull() ?: current.restingHeartRate
                            )
                            onSaveProfile(updated)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_save_profile"),
                        colors = ButtonDefaults.buttonColors(containerColor = ApexOrange)
                    ) {
                        Text(text = "SAVE PHYSIOLOGICAL PROFILE", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
