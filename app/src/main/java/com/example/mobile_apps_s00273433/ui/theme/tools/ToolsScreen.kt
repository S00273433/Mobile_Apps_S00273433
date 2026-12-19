package com.example.mobile_apps_s00273433.ui.theme.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_apps_s00273433.sensors.*
import com.example.mobile_apps_s00273433.ui.theme.AdaptiveTwoPane
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    onBack: () -> Unit,
    viewModel: ToolsViewModel = viewModel(factory = ToolsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onBack() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tools") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::saveReadings,
                icon = {
                    Icon(Icons.Filled.Check, contentDescription = null)
                },
                text = { Text("Save readings") },
            )
        },
    ) { padding ->
        AdaptiveTwoPane(
            modifier = Modifier.padding(padding),
            first = { LevelCard(state.hasAccelerometer, state.level) },
            second = {
                LightCard(state.hasLightSensor, state.lux)
                Spacer(Modifier.height(72.dp))
            },
        )
    }
}

@Composable //the card for the bubble spirit level
private fun LevelCard(available: Boolean, reading: LevelReading?) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Spirit level", style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth())
            when {
                !available -> Text("This device has no accelerometer.")
                reading == null -> CircularProgressIndicator()
                else -> {
                    val level = isLevel(reading.worstDegrees)
                    BubbleLevel(reading, level, Modifier.size(180.dp))
                    Text(
                        if (level) "Level" else "Off by${formatDegrees(reading.worstDegrees)}",
                    style = MaterialTheme.typography.headlineSmall,
                    )
                    Text("Lay the phone flat on the surface you're checking.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable //A bubble level composable. This tilts with the accelerometer reading
private fun BubbleLevel(reading: LevelReading, level: Boolean, modifier:
Modifier = Modifier) {
    val ringColor = MaterialTheme.colorScheme.outline
    val bubbleColor = if (level) MaterialTheme.colorScheme.tertiary else
        MaterialTheme.colorScheme.primary
    val description = if (level) "Level" else "Tilted ${formatDegrees(reading.worstDegrees)}"
    Canvas(modifier.semantics { contentDescription = description }) {
        val radius = size.minDimension / 2
        val middle = center
        drawCircle(color = ringColor, radius = radius - 2.dp.toPx(), center =
            middle, style = Stroke(2.dp.toPx()))
        drawCircle(color = ringColor, radius = radius * 0.18f, center =
            middle, style = Stroke(1.dp.toPx()))

        val reach = radius * 0.8f
        val dx = (reading.xDegrees / 10f).coerceIn(-1f, 1f) * reach
        val dy = (-reading.yDegrees / 10f).coerceIn(-1f, 1f) * reach
        drawCircle(color = bubbleColor, radius = radius * 0.14f, center =
            Offset(middle.x + dx, middle.y + dy))
    }
}

@Composable
private fun LightCard(available: Boolean, lux: Float?) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Light meter", style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth())
            when {
                !available -> Text("This device has no light sensor.")
                lux == null -> CircularProgressIndicator()
                else -> {
                    Text("${lux.roundToInt()} lux", style =
                        MaterialTheme.typography.displaySmall)
                    Text(luxLabel(lux), style =
                        MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    LinearProgressIndicator(
                        progress = { (lux / 1000f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}