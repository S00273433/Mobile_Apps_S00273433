package com.example.mobile_apps_s00273433

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.mobile_apps_s00273433.data.*
import com.example.mobile_apps_s00273433.work.PhotoCleanupWorker

class DIYapp : Application() {
    //creates the repo on first use of the app and gets shared to screens
    val repository by lazy {
        ProjectRepository(AppDatabase.get(this).projectDao()) }
    override fun onCreate() {
        super.onCreate()
        PhotoCleanupWorker.schedule(this)
    }
}

fun CreationExtras.diyApp(): DIYapp = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as DIYapp
