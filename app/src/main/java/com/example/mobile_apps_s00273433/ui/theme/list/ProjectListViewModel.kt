package com.example.mobile_apps_s00273433.ui.theme.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.*
import com.example.mobile_apps_s00273433.DIYapp
import com.example.mobile_apps_s00273433.data.*
import com.example.mobile_apps_s00273433.diyApp
import kotlinx.coroutines.flow.*

class ProjectListViewModel (repository: ProjectRepository) : ViewModel()
{   //reads all projects upon any change to the tables
    val projects: StateFlow<List<Project>?> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    companion object {
        val Factory = viewModelFactory {
            initializer { ProjectListViewModel(diyApp().repository) }
        }
    }
}

