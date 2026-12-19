package com.example.mobile_apps_s00273433.ui.theme.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobile_apps_s00273433.data.Project
import com.example.mobile_apps_s00273433.sensors.*
import com.example.mobile_apps_s00273433.ui.theme.AdaptiveTwoPane
import com.example.mobile_apps_s00273433.ui.theme.components.ProjectPhoto
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenTools: (Long) -> Unit,
    onTakePhoto: (Long) -> Unit,
    onDeleted: () -> Unit,
    viewModel: ProjectDetailViewModel = viewModel(factory =
        ProjectDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(deleted) { if (deleted) onDeleted() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Project details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onEdit(viewModel.projectId) },
                        enabled = state.project != null) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { confirmDelete = true }, enabled =
                        state.project != null) {
                        Icon(Icons.Filled.Delete, contentDescription =
                            "Delete")
                    }
                }
            )
        },
    ) { padding ->
        val project = state.project
        when {
            state.isLoading -> Box(Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            project == null -> Box(Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center) {
                Text("This project no longer exists.")
            }
            else -> AdaptiveTwoPane(
                modifier = Modifier.padding(padding),
                first = { ProjectInfo(project, onOpenTools = {
                    onOpenTools(project.id) }) },
                second = { ProjectPhoto(project.photoPath, onTakePhoto = {
                    onTakePhoto(project.id) }) },
            )
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete project?") },
            text = { Text("This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.delete()
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ProjectInfo(project: Project, onOpenTools: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(project.title, style = MaterialTheme.typography.headlineSmall)
        if (project.room.isNotBlank()) {
            Text(project.room, style = MaterialTheme.typography.titleMedium)
        }
        Text(project.notes.ifBlank { "No notes" }, style =
            MaterialTheme.typography.bodyLarge)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement =
                Arrangement.spacedBy(8.dp)) {
                Text("Saved readings", style =
                    MaterialTheme.typography.titleMedium)
                val level = project.levelDegrees
                Text(
                    if (level == null) "Level: not measured yet"
                    else "Level: ${formatDegrees(level)} off – ${if
                                                                         (isLevel(level)) "level" else "not level"}"
                )
                val lux = project.lux
                Text(
                    if (lux == null) "Light: not measured yet"
                    else "Light: ${lux.roundToInt()} lux – ${luxLabel(lux)}"
                )
                Button(onClick = onOpenTools) { Text("Measure with tools") }
            }
        }
    }
}
