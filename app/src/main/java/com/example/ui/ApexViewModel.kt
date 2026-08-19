package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ActivityEntity
import com.example.data.model.AthleteProfileEntity
import com.example.data.model.DeviceEntity
import com.example.data.model.HealthMetricsEntity
import com.example.data.model.PersonalRecordEntity
import com.example.data.model.RouteEntity
import com.example.data.model.SportType
import com.example.data.model.TelemetrySampleEntity
import com.example.data.model.TrainingSessionEntity
import com.example.engine.DataExportEngine
import com.example.engine.LiveSimulationState
import com.example.engine.PhysiologyEngine
import com.example.engine.SimulationEngine
import com.example.repository.ApexRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ApexViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ApexRepository(application)

    val athleteProfile: StateFlow<AthleteProfileEntity?> = repository.athleteProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allActivities: StateFlow<List<ActivityEntity>> = repository.allActivities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRoutes: StateFlow<List<RouteEntity>> = repository.allRoutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTrainingSessions: StateFlow<List<TrainingSessionEntity>> = repository.allTrainingSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val healthMetricsHistory: StateFlow<List<HealthMetricsEntity>> = repository.healthMetricsHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestHealthMetrics: StateFlow<HealthMetricsEntity?> = repository.latestHealthMetrics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allDevices: StateFlow<List<DeviceEntity>> = repository.allDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personalRecords: StateFlow<List<PersonalRecordEntity>> = repository.personalRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Activity for Detail Analysis
    private val _selectedActivity = MutableStateFlow<ActivityEntity?>(null)
    val selectedActivity: StateFlow<ActivityEntity?> = _selectedActivity.asStateFlow()

    private val _selectedActivityTelemetry = MutableStateFlow<List<TelemetrySampleEntity>>(emptyList())
    val selectedActivityTelemetry: StateFlow<List<TelemetrySampleEntity>> = _selectedActivityTelemetry.asStateFlow()

    // Exported text content modal state
    private val _exportDialogContent = MutableStateFlow<String?>(null)
    val exportDialogContent: StateFlow<String?> = _exportDialogContent.asStateFlow()

    private val _exportFormatTitle = MutableStateFlow<String>("")
    val exportFormatTitle: StateFlow<String> = _exportFormatTitle.asStateFlow()

    // Live Activity Recording Simulation
    private val _liveState = MutableStateFlow<LiveSimulationState?>(null)
    val liveState: StateFlow<LiveSimulationState?> = _liveState.asStateFlow()

    private val _liveTelemetrySamples = MutableStateFlow<MutableList<TelemetrySampleEntity>>(mutableListOf())
    val liveTelemetrySamples: StateFlow<List<TelemetrySampleEntity>> = _liveTelemetrySamples.asStateFlow()

    private var simulationJob: Job? = null
    private var activeSimulatedActivityId: Long = System.currentTimeMillis()

    fun selectActivityForAnalysis(activity: ActivityEntity) {
        _selectedActivity.value = activity
        viewModelScope.launch {
            _selectedActivityTelemetry.value = repository.getTelemetryForActivity(activity.id)
        }
    }

    fun startLiveActivity(sportType: SportType) {
        activeSimulatedActivityId = System.currentTimeMillis()
        val initial = LiveSimulationState(sportType = sportType)
        _liveState.value = initial
        _liveTelemetrySamples.value = mutableListOf()

        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _liveState.value ?: break
                if (!current.isPaused) {
                    val (nextState, sample) = SimulationEngine.generateNextTick(current, activeSimulatedActivityId)
                    _liveState.value = nextState
                    _liveTelemetrySamples.value.add(sample)
                }
            }
        }
    }

    fun togglePauseLiveActivity() {
        val current = _liveState.value ?: return
        _liveState.value = current.copy(isPaused = !current.isPaused)
    }

    fun recordLap() {
        val current = _liveState.value ?: return
        _liveState.value = current.copy(
            lapCount = current.lapCount + 1,
            currentLapDistanceMeters = 0f,
            currentLapDurationSeconds = 0
        )
    }

    fun saveLiveActivity(onSaved: (Long) -> Unit) {
        simulationJob?.cancel()
        val state = _liveState.value ?: return
        val samples = _liveTelemetrySamples.value.toList()

        val profile = athleteProfile.value ?: AthleteProfileEntity()
        val trimp = PhysiologyEngine.calculateTrimp(state.durationSeconds, state.currentHeartRate, profile)

        val newActivity = ActivityEntity(
            title = "${state.sportType.displayName} Session",
            sportType = state.sportType.name,
            timestamp = System.currentTimeMillis(),
            durationSeconds = state.durationSeconds,
            distanceMeters = state.distanceMeters,
            avgPaceSecondsPerKm = state.currentPaceSecondsPerKm,
            maxPaceSecondsPerKm = (state.currentPaceSecondsPerKm * 0.85f),
            avgSpeedKmh = state.currentSpeedKmh,
            maxSpeedKmh = (state.currentSpeedKmh * 1.25f),
            avgHeartRate = state.currentHeartRate,
            maxHeartRate = (state.currentHeartRate + 12).coerceAtMost(profile.maxHeartRate),
            avgCadenceRpm = state.currentCadenceRpm,
            avgPowerWatts = state.currentPowerWatts,
            totalAscentMeters = state.totalAscentMeters,
            totalDescentMeters = state.totalDescentMeters,
            avgGradePct = state.currentGradePct,
            caloriesBurned = state.caloriesBurned,
            trainingLoadScore = trimp,
            weatherCondition = "Clear 18°C, Wind 10 km/h W",
            notes = "Recorded live via Garmin Apex GPS Computer"
        )

        viewModelScope.launch {
            val id = repository.saveActivity(newActivity, samples)
            _liveState.value = null
            _liveTelemetrySamples.value = mutableListOf()
            onSaved(id)
        }
    }

    fun cancelLiveActivity() {
        simulationJob?.cancel()
        _liveState.value = null
        _liveTelemetrySamples.value = mutableListOf()
    }

    fun exportActivityData(activity: ActivityEntity, format: String) {
        viewModelScope.launch {
            val samples = repository.getTelemetryForActivity(activity.id)
            val exportText = when (format.uppercase()) {
                "GPX" -> DataExportEngine.exportToGpx(activity, samples)
                "TCX" -> DataExportEngine.exportToTcx(activity, samples)
                "CSV" -> DataExportEngine.exportToCsv(activity, samples)
                "JSON" -> DataExportEngine.exportToJson(activity, samples)
                else -> DataExportEngine.exportToGpx(activity, samples)
            }
            _exportFormatTitle.value = "$format Export Payload (${samples.size} Telemetry Points)"
            _exportDialogContent.value = exportText
        }
    }

    fun dismissExportDialog() {
        _exportDialogContent.value = null
    }

    fun updateProfile(profile: AthleteProfileEntity) {
        viewModelScope.launch {
            repository.updateAthleteProfile(profile)
        }
    }

    fun completeWorkoutSession(session: TrainingSessionEntity) {
        viewModelScope.launch {
            repository.updateTrainingSession(session.copy(status = "COMPLETED"))
        }
    }
}
