package com.example.mobile_apps_s00273433.ui.theme.camera

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.*
import com.example.mobile_apps_s00273433.data.ProjectRepository
import com.example.mobile_apps_s00273433.diyApp
import com.example.mobile_apps_s00273433.ui.theme.navigation.ARG_PROJECT_ID
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CameraViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: ProjectRepository,
) : ViewModel() {

    private val projectId: Long = checkNotNull(savedStateHandle.get<Long>(ARG_PROJECT_ID))
    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    fun onPhotoSaved(path: String) {
        viewModelScope.launch {
            repository.savePhoto(projectId, path)
            _saved.value = true
        }
    }
    companion object {
        val Factory = viewModelFactory {
            initializer { CameraViewModel(createSavedStateHandle(),
                diyApp().repository) }
        }
    }
}



