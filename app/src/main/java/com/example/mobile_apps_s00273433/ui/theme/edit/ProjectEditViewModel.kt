package com.example.mobile_apps_s00273433.ui.theme.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mobile_apps_s00273433.data.Project
import com.example.mobile_apps_s00273433.data.ProjectRepository
import com.example.mobile_apps_s00273433.diyApp
import com.example.mobile_apps_s00273433.ui.theme.navigation.ARG_PROJECT_ID
import com.example.mobile_apps_s00273433.ui.theme.navigation.NO_ID
import com.example.mobile_apps_s00273433.util.validateTitle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditUiState(
    val title: String = "",
    val room: String = "",
    val notes: String = "",
    val titleError: String? = null,
    val isNew: Boolean = true,
    val savedProjectId: Long? = null,
)

class ProjectEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ProjectRepository,
) : ViewModel() {

    private val projectId: Long = savedStateHandle.get<Long>(ARG_PROJECT_ID) ?: NO_ID
    private var original: Project? = null
    private var saving = false
    private val _uiState = MutableStateFlow(EditUiState(isNew = projectId == NO_ID))
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    init {
        if (projectId != NO_ID) {
            viewModelScope.launch {
                repository.get(projectId)?.let { project ->
                    original = project
                    _uiState.update {
                        it.copy(
                            title = project.title,
                            room = project.room,
                            notes = project.notes
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null) }
    fun onRoomChange(value: String) = _uiState.update { it.copy(room = value) }
    fun onNotesChange(value: String) = _uiState.update { it.copy(notes = value) }

    fun save() {
        val form = _uiState.value
        if (saving || (!form.isNew && original == null)) return // busy, or still loading
        val error = validateTitle(form.title)
        if (error != null) {
            _uiState.update { it.copy(titleError = error) }
            return
        }
        saving = true
        viewModelScope.launch {
            val title = form.title.trim()
            val room = form.room.trim()
            val notes = form.notes.trim()
            val existing = original
            val id = if (existing == null) {
                repository.add(Project(title = title, room = room, notes = notes))
            } else {
                repository.update(existing.copy(title = title, room = room, notes = notes))
                existing.id
            }
            _uiState.update { it.copy(savedProjectId = id) }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ProjectEditViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = diyApp().repository
                )
            }
        }
    }
}

