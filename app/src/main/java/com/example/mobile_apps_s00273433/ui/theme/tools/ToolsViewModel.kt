package com.example.mobile_apps_s00273433.ui.theme.tools

import android.app.Application
import android.hardware.Sensor
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.*
import com.example.mobile_apps_s00273433.data.ProjectRepository
import com.example.mobile_apps_s00273433.diyApp
import com.example.mobile_apps_s00273433.sensors.*
import com.example.mobile_apps_s00273433.ui.theme.navigation.ARG_PROJECT_ID
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ToolsUiState(
    val hasAccelerometer: Boolean = true,
    val hasLightSensor: Boolean = true,
    val level: LevelReading? = null,
    val lux: Float? = null,
    val saved: Boolean = false,
)

class ToolsViewModel(
    app: Application,
    savedStateHandle: SavedStateHandle,
    private val repository: ProjectRepository,
) : AndroidViewModel(app) {
    private val projectId: Long = checkNotNull(savedStateHandle.get<Long>
        (ARG_PROJECT_ID))
    private val hasAccelerometer = app.hasSensor(Sensor.TYPE_ACCELEROMETER)
    private val hasLightSensor = app.hasSensor(Sensor.TYPE_LIGHT)
    private var smoothed: FloatArray? = null
    private val saved = MutableStateFlow(false)

    //accelerometer sensor
    private val level: Flow<LevelReading?> =
        app.sensorValues(Sensor.TYPE_ACCELEROMETER)
            .map<FloatArray, LevelReading?> { raw ->
                val values = lowPass(raw, smoothed).also { smoothed = it }
                levelReading(values[0], values[1], values[2])
            }
            .onStart { emit(null) }

    //light sensor
    private val lux: Flow<Float?> = app.sensorValues(Sensor.TYPE_LIGHT)
        .map<FloatArray, Float?> { it[0] }
        .onStart { emit(null) }
    val uiState: StateFlow<ToolsUiState> =
        combine(level, lux, saved) { currentLevel, currentLux, isSaved ->
            ToolsUiState(hasAccelerometer, hasLightSensor, currentLevel,
                currentLux, isSaved)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000), //5s timer
            initialValue = ToolsUiState(hasAccelerometer, hasLightSensor),
        )

    //saves the current sensor reading to the project
    fun saveReadings() {
        val state = uiState.value
        viewModelScope.launch {
            repository.saveReadings(projectId, state.level?.worstDegrees,
                state.lux)
            saved.value = true
        }
    }
    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = diyApp()
                ToolsViewModel(app, createSavedStateHandle(), app.repository)
            }
        }
    }
}
