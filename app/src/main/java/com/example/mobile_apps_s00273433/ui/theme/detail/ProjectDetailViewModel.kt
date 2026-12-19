package com.example.mobile_apps_s00273433.ui.theme.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.*
import com.example.mobile_apps_s00273433.data.*
import com.example.mobile_apps_s00273433.diyApp
import com.example.mobile_apps_s00273433.ui.theme.navigation.ARG_PROJECT_ID
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DetailUiState(val isLoading: Boolean = true, val project: Project? = null)

class ProjectDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ProjectRepository, ) : ViewModel()
{
    val projectId: Long = checkNotNull(savedStateHandle.get<Long>
        (ARG_PROJECT_ID))

    val uiState: StateFlow<DetailUiState> = repository.observe(projectId)
        .map { DetailUiState(isLoading = false, project = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000),
            DetailUiState())

    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    fun delete() {
        val project = uiState.value.project ?: return
        viewModelScope.launch {
            repository.delete(project)
            _deleted.value = true
        }
    }
    companion object {
        val Factory = viewModelFactory {
            initializer { ProjectDetailViewModel(createSavedStateHandle(),
                diyApp().repository) }
        }
    }
}