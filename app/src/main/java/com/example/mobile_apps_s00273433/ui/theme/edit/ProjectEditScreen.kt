package com.example.mobile_apps_s00273433.ui.theme.edit

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectEditScreen(
    onCancel: () -> Unit,
    onSaved: (id: Long, wasNew: Boolean) -> Unit,
    viewModel: ProjectEditViewModel = viewModel(factory =
        ProjectEditViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()


    //waits to be told saving is complete by Viewmodel and then navigates
    LaunchedEffect(state.savedProjectId) {
        state.savedProjectId?.let { onSaved(it, state.isNew) }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isNew) "New project" else "Edit project") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(
                            Icons.Filled.Close, contentDescription =
                                "Cancel"
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val titleError = state.titleError
                OutlinedTextField(
                    value = state.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text("Title") },
                    isError = titleError != null,
                    supportingText = if (titleError != null) {
                        {
                            Text(titleError)
                        }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("titleField"),
                )
                OutlinedTextField(
                    value = state.room,
                    onValueChange = viewModel::onRoomChange,
                    label = { Text("Room (e.g. Kitchen)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.notes,
                    onValueChange = viewModel::onNotesChange,
                    label = { Text("Notes") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        12.dp,
                        Alignment.End
                    ),
                ) {
                    OutlinedButton(onClick = onCancel) { Text("Cancel") }
                    Button(onClick = viewModel::save) { Text("Save") }
                }
            }
        }
    }
}

